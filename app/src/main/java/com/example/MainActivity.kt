package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.signOut
import com.example.data.model.DemoCatalogSeed
import com.example.data.model.Order
import com.example.data.model.PendingRegistrationData
import com.example.data.model.Product
import com.example.data.model.SupportTicket
import com.example.data.model.UserProfile
import com.example.data.repository.EasyPayRepository
import com.example.ui.components.EasyPayWordmark
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LandingAuthScreen
import com.example.ui.screens.OneDeliveryScreen
import com.example.ui.screens.OnePayScreen
import com.example.ui.screens.OneProtectionScreen
import com.example.ui.screens.OneShoppingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.EasyPayBlue
import com.example.ui.theme.EasyPayOneTheme
import com.example.ui.viewmodel.EasyPayViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EasyPayOneTheme {
                EasyPayAppRoot()
            }
        }
    }
}

private enum class CustomerDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    DASHBOARD("dashboard", "Início", Icons.Filled.Home, Icons.Outlined.Home),
    SHOPPING("one_shopping", "Shopping", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
    PAY("one_pay", "One Pay", Icons.Filled.CreditCard, Icons.Outlined.CreditCard),
    DELIVERY("one_delivery", "Encomendas", Icons.Filled.LocalShipping, Icons.Outlined.LocalShipping),
    PROTECTION("one_protection", "Proteção", Icons.Filled.Security, Icons.Outlined.Security),
    PROFILE("profile", "Perfil", Icons.Filled.Person, Icons.Outlined.Person),
}

private const val ROUTE_ADMIN = "admin_panel"

@Composable
fun EasyPayAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var pendingRegistration by remember { mutableStateOf<PendingRegistrationData?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        LandingAuthScreen(
            onPrepareRegistration = { pendingRegistration = it },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: EasyPayViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY em falta"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        EasyPayViewModel(
                            repository = EasyPayRepository(db),
                            currentUserId = uid,
                            authEmail = user.email.orEmpty(),
                            authDisplayName = user.displayName.orEmpty(),
                            isEmailVerified = user.isEmailVerified,
                            pendingRegistration = pendingRegistration
                        )
                    }
                }
            )

            AuthenticatedEasyPayApp(
                viewModel = viewModel,
                onSignOut = {
                    pendingRegistration = null
                    signOut(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null }
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedEasyPayApp(
    viewModel: EasyPayViewModel,
    onSignOut: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: CustomerDestination.DASHBOARD.route

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val addressesState by viewModel.addressesState.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val ordersState by viewModel.userOrdersState.collectAsStateWithLifecycle()
    val ticketsState by viewModel.userTicketsState.collectAsStateWithLifecycle()
    val platformConfig by viewModel.platformConfig.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsStateWithLifecycle()
    val isAdminAuthorized by viewModel.isAdminAuthorized.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrdersState.collectAsStateWithLifecycle()
    val adminProductsState by viewModel.adminProductsState.collectAsStateWithLifecycle()
    val adminTicketsState by viewModel.adminTicketsState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()

    val userProfile: UserProfile? = (profileState as? UiState.Success)?.data
    val addresses = (addressesState as? UiState.Success)?.data.orEmpty()
    val products: List<Product> = (productsState as? UiState.Success)?.data ?: DemoCatalogSeed.initialProducts
    val orders: List<Order> = (ordersState as? UiState.Success)?.data.orEmpty()
    val tickets: List<SupportTicket> = (ticketsState as? UiState.Success)?.data.orEmpty()
    val cartCount = cartItems.sumOf { it.quantity }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (currentRoute == ROUTE_ADMIN) {
        AdminPanelScreen(
            isAdminAuthorized = isAdminAuthorized,
            isAdminUnlocked = isAdminUnlocked,
            authEmail = viewModel.authEmail,
            orders = (adminOrdersState as? UiState.Success)?.data.orEmpty(),
            products = (adminProductsState as? UiState.Success)?.data.orEmpty(),
            clients = (adminUsersState as? UiState.Success)?.data.orEmpty(),
            tickets = (adminTicketsState as? UiState.Success)?.data.orEmpty(),
            platformConfig = platformConfig,
            isBusy = isBusy,
            onUnlock = viewModel::unlockAdminPanel,
            onLockAndExit = {
                viewModel.lockAdminPanel()
                navController.popBackStack()
            },
            onSeedCatalog = viewModel::seedCatalogAdmin,
            onSaveProduct = viewModel::saveProductAdmin,
            onDeleteProduct = viewModel::deleteProductAdmin,
            onUpdateOrderStatus = viewModel::updateOrderStatusAdmin,
            onUpdateTicket = viewModel::updateTicketAdmin,
            onToggleUserStatus = viewModel::toggleUserStatusAdmin,
            onSavePlatformConfig = viewModel::savePlatformConfigAdmin
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { EasyPayWordmark(showSlogan = false) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    actions = {
                        IconButton(
                            onClick = { navigateToTab(CustomerDestination.PAY.route) },
                            modifier = Modifier.testTag("btn_topbar_cart")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (cartCount > 0) {
                                        Badge(containerColor = EasyPayBlue) {
                                            Text(cartCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.ShoppingBag, contentDescription = "Carrinho One Pay")
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        CustomerDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    if (dest == CustomerDestination.PAY && cartCount > 0) {
                                        BadgedBox(badge = { Badge { Text(cartCount.toString()) } }) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                if (useRail) {
                    NavigationRail {
                        CustomerDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = CustomerDestination.DASHBOARD.route
                    ) {
                        composable(CustomerDestination.DASHBOARD.route) {
                            DashboardScreen(
                                userProfile = userProfile,
                                fallbackName = viewModel.authDisplayName,
                                products = products,
                                platformConfig = platformConfig,
                                searchQuery = searchQuery,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSearchSubmitted = { navigateToTab(CustomerDestination.SHOPPING.route) },
                                onQuickActionShop = { navigateToTab(CustomerDestination.SHOPPING.route) },
                                onQuickActionPay = { navigateToTab(CustomerDestination.PAY.route) },
                                onQuickActionDelivery = { navigateToTab(CustomerDestination.DELIVERY.route) },
                                onQuickActionSupport = { navigateToTab(CustomerDestination.PROTECTION.route) },
                                onCategorySelected = { category ->
                                    viewModel.selectCategory(category)
                                    navigateToTab(CustomerDestination.SHOPPING.route)
                                },
                                onProductClick = {
                                    viewModel.selectCategory(it.category)
                                    navigateToTab(CustomerDestination.SHOPPING.route)
                                },
                                onAddToCart = viewModel::addToCart,
                                onSimulateTopUp = viewModel::simulateDemoTopUp
                            )
                        }

                        composable(CustomerDestination.SHOPPING.route) {
                            OneShoppingScreen(
                                products = products,
                                platformConfig = platformConfig,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                cartCount = cartCount,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onAddToCart = viewModel::addToCart,
                                onOpenCart = { navigateToTab(CustomerDestination.PAY.route) }
                            )
                        }

                        composable(CustomerDestination.PAY.route) {
                            OnePayScreen(
                                cartItems = cartItems,
                                platformConfig = platformConfig,
                                userProfile = userProfile,
                                addresses = addresses,
                                selectedPaymentMethod = selectedPaymentMethod,
                                isBusy = isBusy,
                                onSelectPaymentMethod = viewModel::selectPaymentMethod,
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onGoToShopping = { navigateToTab(CustomerDestination.SHOPPING.route) },
                                onSubmitSimulatedOrder = { name, phone, addr ->
                                    viewModel.submitSimulatedOrder(name, phone, addr) {
                                        navigateToTab(CustomerDestination.DELIVERY.route)
                                    }
                                }
                            )
                        }

                        composable(CustomerDestination.DELIVERY.route) {
                            OneDeliveryScreen(
                                orders = orders,
                                onGoToShopping = { navigateToTab(CustomerDestination.SHOPPING.route) }
                            )
                        }

                        composable(CustomerDestination.PROTECTION.route) {
                            OneProtectionScreen(
                                userProfile = userProfile,
                                fallbackName = viewModel.authDisplayName,
                                fallbackEmail = viewModel.authEmail,
                                tickets = tickets,
                                isBusy = isBusy,
                                onSubmitTicket = viewModel::submitSupportTicket
                            )
                        }

                        composable(CustomerDestination.PROFILE.route) {
                            ProfileScreen(
                                userProfile = userProfile,
                                fallbackName = viewModel.authDisplayName,
                                fallbackEmail = viewModel.authEmail,
                                addresses = addresses,
                                orders = orders,
                                platformConfig = platformConfig,
                                isAdminAuthorized = isAdminAuthorized,
                                onUpdateProfile = viewModel::saveProfile,
                                onAddAddress = viewModel::addDeliveryAddress,
                                onDeleteAddress = viewModel::deleteDeliveryAddress,
                                onOpenAdminPanel = { navController.navigate(ROUTE_ADMIN) },
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }
}
