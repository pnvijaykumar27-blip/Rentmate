package com.smamove.rentmate.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smamove.rentmate.model.Property
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.ImageHelper
import com.smamove.rentmate.view.*
import com.smamove.rentmate.viewmodel.*
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    dashboardViewModel: DashboardViewModel = viewModel(),
    propertyViewModel: PropertyViewModel = viewModel(),
    tenantViewModel: TenantViewModel = viewModel(),
    paymentViewModel: PaymentViewModel = viewModel(),
    maintenanceViewModel: MaintenanceViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel(),
    rentalPredictionViewModel: RentalPredictionViewModel = viewModel(),
    themeViewModel: ThemeViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsState()
    val authLoading by authViewModel.isLoading.collectAsState()
    val authError by authViewModel.errorMessage.collectAsState()
    val authSuccess by authViewModel.successMessage.collectAsState()

    val properties by propertyViewModel.properties.collectAsState()
    val isPropertiesLoading by propertyViewModel.isLoading.collectAsState()
    val isPropertiesPaginating by propertyViewModel.isPaginating.collectAsState()
    val hasMoreProperties by propertyViewModel.hasMore.collectAsState()
    val tenants by tenantViewModel.tenants.collectAsState()
    val payments by paymentViewModel.payments.collectAsState()
    val landlordStats by dashboardViewModel.landlordStats.collectAsState()
    val requests by maintenanceViewModel.requests.collectAsState()
    val selectedRequest by maintenanceViewModel.selectedRequest.collectAsState()
    val conversations by chatViewModel.conversationsFlow.collectAsState()
    val messages by chatViewModel.messages.collectAsState()
    val currentReceipt by paymentViewModel.currentReceipt.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    val nextRoute = if (currentUser.id.isNotBlank()) {
                        Screen.Dashboard.route
                    } else {
                        Screen.Welcome.route
                    }
                    navController.navigate(nextRoute) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onGetStartedClick = { navController.navigate(Screen.RoleSelection.route) },
                onAlreadyHaveAccountClick = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    authViewModel.selectRole(role)
                    authViewModel.clearMessages()
                    navController.navigate(Screen.SignUp.route)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                isLoading = authLoading,
                errorMessage = authError,
                successMessage = authSuccess,
                onLoginClick = { email, password ->
                    coroutineScope.launch {
                        val result = authViewModel.login(email, password)
                        if (result.isSuccess) {
                            dashboardViewModel.refreshData()
                            propertyViewModel.refresh()
                            tenantViewModel.refresh()
                            paymentViewModel.refresh()
                            maintenanceViewModel.refresh()
                            chatViewModel.refreshConversations()

                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    }
                },
                onBiometricLoginClick = {
                    dashboardViewModel.refreshData()
                    propertyViewModel.refresh()
                    tenantViewModel.refresh()
                    paymentViewModel.refresh()
                    maintenanceViewModel.refresh()
                    chatViewModel.refreshConversations()

                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onSignUpClick = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.RoleSelection.route)
                },
                onForgotPasswordClick = { /* Forgot pass */ },
                onBackClick = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                isLoading = authLoading,
                errorMessage = authError,
                onSignUpClick = { name, email, phone, password, role ->
                    coroutineScope.launch {
                        val result = authViewModel.signUp(name, email, phone, role, password)
                        if (result.isSuccess) {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.SignUp.route) { inclusive = true }
                            }
                        }
                    }
                },
                onLoginClick = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Login.route)
                },
                onBackClick = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Dashboard.route) {
            if (currentUser.role == UserRole.LANDLORD) {
                LandlordDashboardScreen(
                    user = currentUser,
                    properties = properties,
                    stats = landlordStats,
                    payments = payments,
                    requests = requests,
                    onNavigate = { route -> navController.navigate(route) }
                )
            } else {
                TenantDashboardScreen(
                    user = currentUser,
                    payments = payments,
                    requests = requests,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
        }

        composable(Screen.Properties.route) {
            PropertyListScreen(
                properties = properties,
                userRole = currentUser.role,
                isLoading = isPropertiesLoading,
                isPaginating = isPropertiesPaginating,
                hasMore = hasMoreProperties,
                onRefresh = { force -> propertyViewModel.refresh(force = force) },
                onLoadMore = { propertyViewModel.loadNextPage() },
                onFilterChange = { loc, cat, bhkStr, rentRange, sortStr, search ->
                    val parsedBhk = when (bhkStr) {
                        "1 BHK" -> 1
                        "2 BHK" -> 2
                        "3 BHK" -> 3
                        else -> null
                    }
                    val (minRent, maxRent) = when (rentRange) {
                        "Under ₹15k" -> Pair(null, 15000.0)
                        "₹15k - ₹30k" -> Pair(15000.0, 30000.0)
                        "Above ₹30k" -> Pair(30000.0, null)
                        else -> Pair(null, null)
                    }
                    val sortParam = when (sortStr) {
                        "Rent: Low to High" -> "rent_asc"
                        "Rent: High to Low" -> "rent_desc"
                        else -> null
                    }
                    propertyViewModel.refresh(
                        location = if (loc == "All") null else loc,
                        propertyType = if (cat == "All") null else cat,
                        bhk = parsedBhk,
                        minRent = minRent,
                        maxRent = maxRent,
                        sort = sortParam,
                        search = search.ifBlank { null },
                        force = true
                    )
                },
                onToggleFavorite = { id -> propertyViewModel.toggleFavorite(id) },
                onDeleteProperty = { id ->
                    coroutineScope.launch {
                        propertyViewModel.deleteProperty(id)
                    }
                },
                onPropertyClick = { prop ->
                    navController.navigate(Screen.PropertyDetail.createRoute(prop.id))
                },
                onAddPropertySubmit = { name, address, city, rent, photoUri ->
                    coroutineScope.launch {
                        val photoPart = if (photoUri != null) {
                            ImageHelper.compressAndCreateMultipart(context, photoUri, "photo", "property")
                        } else null
                        propertyViewModel.addProperty(name, address, city, rent, photoPart)
                        propertyViewModel.refresh(force = true)
                    }
                },
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(
            route = Screen.PropertyDetail.route,
            arguments = listOf(navArgument("propertyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId") ?: ""
            val property = properties.find { it.id == propertyId } ?: properties.firstOrNull() ?: Property()
            PropertyDetailScreen(
                property = property,
                userRole = currentUser.role,
                onBackClick = { navController.popBackStack() },
                onToggleFavorite = { id -> propertyViewModel.toggleFavorite(id) },
                onNavigateToChat = {
                    chatViewModel.refreshMessages("1")
                    navController.navigate(Screen.Chat.route)
                },
                onNavigateToMaintenance = {
                    navController.navigate(Screen.Maintenance.route)
                }
            )
        }

        composable(Screen.Tenants.route) {
            TenantListScreen(
                tenants = tenants,
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Payments.route) {
            PaymentScreen(
                payments = payments,
                userRole = currentUser.role,
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.PayRent.route) {
            val pendingPayment = payments.firstOrNull { it.status.equals("Pending", ignoreCase = true) || it.status.equals("Overdue", ignoreCase = true) } ?: payments.firstOrNull()
            PayRentScreen(
                user = currentUser,
                amountDue = pendingPayment?.amount ?: currentUser.monthlyRent,
                dueDate = pendingPayment?.dateOrDue ?: "Due 15th of the month",
                onPaySuccess = { method, onFinished ->
                    val paymentIdToPay = pendingPayment?.id ?: "1"
                    coroutineScope.launch {
                        val result = paymentViewModel.processPayment(paymentIdToPay, method)
                        if (result.isSuccess) {
                            onFinished(true, null)
                            dashboardViewModel.refreshData()
                            navController.navigate(Screen.PaymentSuccessful.route)
                        } else {
                            onFinished(false, result.exceptionOrNull()?.message ?: "Payment processing failed.")
                        }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.PaymentSuccessful.route) {
            PaymentSuccessfulScreen(
                onDownloadReceiptClick = { navController.navigate(Screen.Receipt.route) },
                onBackToDashboardClick = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Receipt.route) {
            androidx.compose.runtime.LaunchedEffect(Unit) {
                if (currentReceipt == null) {
                    paymentViewModel.fetchReceipt()
                }
                paymentViewModel.refresh()
            }
            ReceiptScreen(
                receipt = currentReceipt,
                payments = payments,
                userRole = currentUser.role,
                onSelectPayment = { paymentId ->
                    paymentViewModel.fetchReceipt(paymentId)
                },
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Maintenance.route) {
            MaintenanceScreen(
                requests = requests,
                userRole = currentUser.role,
                onNewRequestClick = { navController.navigate(Screen.NewMaintenance.route) },
                onRequestClick = { req ->
                    maintenanceViewModel.selectRequest(req)
                    navController.navigate(Screen.MaintenanceStatus.route)
                },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.NewMaintenance.route) {
            NewMaintenanceRequestScreen(
                propertyName = currentUser.propertyName,
                unitDetails = currentUser.unitDetails,
                onSubmitClick = { title, cat, desc, priority, photoUri ->
                    coroutineScope.launch {
                        val photoPart = if (photoUri != null) {
                            ImageHelper.compressAndCreateMultipart(context, photoUri, "photo", "maint")
                        } else null
                        val result = maintenanceViewModel.submitNewRequest(title, cat, desc, priority, photoPart)
                        if (result.isSuccess) {
                            dashboardViewModel.refreshData()
                            navController.navigate(Screen.RequestSubmitted.route)
                        }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.MaintenanceStatus.route) {
            val req = selectedRequest ?: requests.firstOrNull()
            if (req != null) {
                MaintenanceStatusScreen(
                    request = req,
                    userRole = currentUser.role,
                    onAdvanceStatus = { code, nextStatus, note ->
                        coroutineScope.launch {
                            maintenanceViewModel.advanceStatus(code, nextStatus, note)
                        }
                    },
                    onMessageLandlordClick = { navController.navigate(Screen.Chat.route) },
                    onBackClick = { navController.popBackStack() },
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
        }

        composable(Screen.RequestSubmitted.route) {
            RequestSubmittedScreen(
                request = selectedRequest,
                userRole = currentUser.role,
                onViewStatusClick = { navController.navigate(Screen.MaintenanceStatus.route) },
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Messages.route) {
            MessagesScreen(
                conversations = conversations,
                userRole = currentUser.role,
                onConversationClick = { conv ->
                    chatViewModel.refreshMessages(conv.id)
                    navController.navigate(Screen.Chat.route)
                },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Chat.route) {
            ChatScreen(
                messages = messages,
                userRole = currentUser.role,
                user = currentUser,
                onSendMessage = { text -> chatViewModel.sendMessage(text) },
                onPollMessages = { chatViewModel.refreshMessages() },
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                user = currentUser,
                authViewModel = authViewModel,
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                userRole = currentUser.role,
                authViewModel = authViewModel,
                themeViewModel = themeViewModel,
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.RentalPrediction.route) {
            RentalPricePredictionScreen(
                viewModel = rentalPredictionViewModel,
                onBackClick = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }
    }
}
