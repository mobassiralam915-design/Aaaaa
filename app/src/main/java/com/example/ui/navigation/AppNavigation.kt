package com.example.ui.navigation

import android.app.Application
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.auth.authStateFlow
import com.example.data.repository.MarketplaceRepository
import com.example.ui.components.AllGameIdStorLogo
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AllGameIdsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyOrdersScreen
import com.example.ui.screens.OrderScreen
import com.example.ui.screens.ProductDetailsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.CardOutline
import com.example.ui.theme.DarkSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonGreenDim
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureIce
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val HOME = "home"
    const val ALL_IDS = "all_ids"
    const val MY_ORDERS = "my_orders"
    const val SUPPORT = "support"
    const val PROFILE = "profile"
    const val PRODUCT_DETAILS = "product_details/{productId}"
    const val ORDER_FORM = "order_form/{productId}"
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_DASHBOARD = "admin_dashboard"

    fun productDetails(productId: String) = "product_details/$productId"
    fun orderForm(productId: String) = "order_form/$productId"
}

private data class TopLevelTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedStorefront(
                uid = user.uid,
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty(),
                photoUrl = user.photoUrl?.toString().orEmpty()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedStorefront(
    uid: String,
    displayName: String,
    email: String,
    photoUrl: String
) {
    val viewModel: MarketplaceViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) as Application
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MarketplaceViewModel(
                    repository = MarketplaceRepository(db),
                    currentUserId = uid,
                    userDisplayName = displayName,
                    userEmail = email,
                    userPhotoUrl = photoUrl
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminUnlocked by viewModel.adminSessionUnlocked.collectAsStateWithLifecycle()
    val gameIdsState by viewModel.gameIdsState.collectAsStateWithLifecycle()
    val bannersState by viewModel.bannersState.collectAsStateWithLifecycle()
    val adsState by viewModel.adsState.collectAsStateWithLifecycle()
    val supportConfig by viewModel.supportConfig.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val myOrdersState by viewModel.myOrdersState.collectAsStateWithLifecycle()
    val mySupportState by viewModel.mySupportMessagesState.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrdersState.collectAsStateWithLifecycle()
    val adminSupportState by viewModel.adminSupportMessagesState.collectAsStateWithLifecycle()
    val actionFeedback by viewModel.actionFeedback.collectAsStateWithLifecycle()

    val tabs = remember {
        listOf(
            TopLevelTab(Routes.HOME, "Home", Icons.Default.Home),
            TopLevelTab(Routes.ALL_IDS, "All IDs", Icons.Default.GridView),
            TopLevelTab(Routes.MY_ORDERS, "Orders", Icons.Default.ReceiptLong),
            TopLevelTab(Routes.SUPPORT, "Support", Icons.Default.SupportAgent),
            TopLevelTab(Routes.PROFILE, "Account", Icons.Default.Person)
        )
    }

    val showMainChrome = currentRoute != Routes.ADMIN_DASHBOARD

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp && showMainChrome

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (showMainChrome) {
                    TopAppBar(
                        title = { AllGameIdStorLogo(compact = true) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = DarkSlate,
                            titleContentColor = PureIce
                        ),
                        actions = {
                            IconButton(
                                onClick = {
                                    if (isAdmin && adminUnlocked) {
                                        navController.navigate(Routes.ADMIN_DASHBOARD)
                                    } else {
                                        navController.navigate(Routes.ADMIN_LOGIN)
                                    }
                                },
                                modifier = Modifier.size(48.dp).testTag("topbar_admin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin Portal",
                                    tint = if (isAdmin) NeonGreen else ElectricBlue
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (showMainChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = DarkSlate,
                        tonalElevation = 0.dp
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonGreen,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = NeonGreenDim,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = DarkSlate
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonGreen,
                                    selectedTextColor = NeonGreen,
                                    indicatorColor = NeonGreenDim,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            gameIdsState = gameIdsState,
                            bannersState = bannersState,
                            adsState = adsState,
                            supportConfig = supportConfig,
                            isAdmin = isAdmin,
                            onNavigateAllIds = { navController.navigate(Routes.ALL_IDS) },
                            onNavigateOrders = { navController.navigate(Routes.MY_ORDERS) },
                            onNavigateSupport = { navController.navigate(Routes.SUPPORT) },
                            onNavigateAdmin = { navController.navigate(Routes.ADMIN_LOGIN) },
                            onProductDetails = { id -> navController.navigate(Routes.productDetails(id)) },
                            onOrderNow = { id -> navController.navigate(Routes.orderForm(id)) }
                        )
                    }

                    composable(Routes.ALL_IDS) {
                        AllGameIdsScreen(
                            gameIdsState = gameIdsState,
                            isAdmin = isAdmin,
                            onProductDetails = { id -> navController.navigate(Routes.productDetails(id)) },
                            onOrderNow = { id -> navController.navigate(Routes.orderForm(id)) },
                            onNavigateAdmin = { navController.navigate(Routes.ADMIN_LOGIN) }
                        )
                    }

                    composable(
                        route = Routes.PRODUCT_DETAILS,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { entry ->
                        val productId = entry.arguments?.getString("productId").orEmpty()
                        val product = (gameIdsState as? UiState.Success)?.data?.firstOrNull { it.id == productId }
                        ProductDetailsScreen(
                            product = product,
                            onBack = { navController.popBackStack() },
                            onOrderNow = { id -> navController.navigate(Routes.orderForm(id)) },
                            onAskSupport = { navController.navigate(Routes.SUPPORT) }
                        )
                    }

                    composable(
                        route = Routes.ORDER_FORM,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { entry ->
                        val productId = entry.arguments?.getString("productId").orEmpty()
                        val product = (gameIdsState as? UiState.Success)?.data?.firstOrNull { it.id == productId }
                        OrderScreen(
                            product = product,
                            userProfile = userProfile,
                            supportConfig = supportConfig,
                            actionFeedback = actionFeedback,
                            onSubmitOrder = { name, phone, b64, notes ->
                                if (product != null) {
                                    viewModel.submitOrder(product, name, phone, b64, notes)
                                }
                            },
                            onClearFeedback = { viewModel.clearFeedback() },
                            onBack = { navController.popBackStack() },
                            onGoToMyOrders = {
                                navController.navigate(Routes.MY_ORDERS) {
                                    popUpTo(Routes.HOME)
                                }
                            }
                        )
                    }

                    composable(Routes.MY_ORDERS) {
                        MyOrdersScreen(
                            ordersState = myOrdersState,
                            onBrowseCatalog = { navController.navigate(Routes.ALL_IDS) }
                        )
                    }

                    composable(Routes.SUPPORT) {
                        SupportScreen(
                            supportConfig = supportConfig,
                            userProfile = userProfile,
                            myMessagesState = mySupportState,
                            actionFeedback = actionFeedback,
                            onSendMessage = { name, phone, subject, msg ->
                                viewModel.sendSupportMessage(name, phone, subject, msg)
                            },
                            onClearFeedback = { viewModel.clearFeedback() }
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            userProfile = userProfile,
                            userEmail = email,
                            isAdmin = isAdmin,
                            actionFeedback = actionFeedback,
                            onSaveProfile = { name, phone, ign ->
                                viewModel.updateProfile(name, phone, ign)
                            },
                            onOpenAdminLogin = { navController.navigate(Routes.ADMIN_LOGIN) },
                            onClearFeedback = { viewModel.clearFeedback() }
                        )
                    }

                    composable(Routes.ADMIN_LOGIN) {
                        AdminLoginScreen(
                            currentEmail = email,
                            isAdmin = isAdmin,
                            onRefreshAdmin = { viewModel.refreshAdminStatus() },
                            onUnlockAdminDashboard = {
                                viewModel.unlockAdminDashboard()
                                navController.navigate(Routes.ADMIN_DASHBOARD) {
                                    popUpTo(Routes.ADMIN_LOGIN) { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.ADMIN_DASHBOARD) {
                        if (!isAdmin || !adminUnlocked) {
                            AdminLoginScreen(
                                currentEmail = email,
                                isAdmin = isAdmin,
                                onRefreshAdmin = { viewModel.refreshAdminStatus() },
                                onUnlockAdminDashboard = { viewModel.unlockAdminDashboard() },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            AdminDashboardScreen(
                                gameIdsState = gameIdsState,
                                ordersState = adminOrdersState,
                                bannersState = bannersState,
                                adsState = adsState,
                                supportConfig = supportConfig,
                                supportMessagesState = adminSupportState,
                                actionFeedback = actionFeedback,
                                onClearFeedback = { viewModel.clearFeedback() },
                                onSaveGameId = { id, name, price, desc, tier, status, feat, b64, url ->
                                    viewModel.saveGameId(id, name, price, desc, tier, status, feat, b64, url)
                                },
                                onToggleProductStatus = { viewModel.toggleProductStatus(it) },
                                onDeleteGameId = { viewModel.deleteGameId(it) },
                                onUpdateOrderStatus = { ord, status, note, markSold ->
                                    viewModel.updateOrderStatus(ord, status, note, markSold)
                                },
                                onSaveBanner = { id, title, sub, cta, b64, active, order ->
                                    viewModel.saveBanner(id, title, sub, cta, b64, active, order)
                                },
                                onDeleteBanner = { viewModel.deleteBanner(it) },
                                onSaveAd = { id, title, desc, badge, url, b64, active ->
                                    viewModel.saveAdvertisement(id, title, desc, badge, url, b64, active)
                                },
                                onDeleteAd = { viewModel.deleteAdvertisement(it) },
                                onSaveSupportConfig = { phone, tg, wa, hrs, ann ->
                                    viewModel.saveSupportConfig(phone, tg, wa, hrs, ann)
                                },
                                onResolveSupportMessage = { id, reply ->
                                    viewModel.resolveSupportMessage(id, reply)
                                },
                                onExitAdmin = {
                                    viewModel.lockAdminDashboard()
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
