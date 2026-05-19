package com.example.anthar_jalawatchnaturalresources

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.anthar_jalawatchnaturalresources.data.BorewellLog
import com.example.anthar_jalawatchnaturalresources.location.LocationTracker
import com.example.anthar_jalawatchnaturalresources.ui.screens.*
import com.example.anthar_jalawatchnaturalresources.ui.theme.AntharJalaWatchNaturalResourcesTheme
import com.example.anthar_jalawatchnaturalresources.ui.viewmodel.BorewellViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AntharJalaWatchNaturalResourcesTheme {
                val viewModel: BorewellViewModel = viewModel()
                MainScreen(viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Login : Screen("login", "Login", Icons.Default.Lock)
    object SignUp : Screen("signup", "Sign Up", Icons.Default.PersonAdd)
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Map : Screen("map", "Map", Icons.Default.Place)
    object Add : Screen("add", "Add", Icons.Default.AddCircle)
    object Alerts : Screen("alerts", "Alerts", Icons.Default.Notifications)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object EditProfile : Screen("edit_profile", "Edit Profile", Icons.Default.Edit)
    object RechargeGuide : Screen("guide", "Guide", Icons.AutoMirrored.Filled.MenuBook)
    object Insights : Screen("insights", "Insights", Icons.Default.BarChart)
    object BorewellDetails : Screen("details", "Details", Icons.Default.Info)
    object MyLogs : Screen("my_logs", "My Logs", Icons.Default.History)
    object Rainfall : Screen("rainfall", "Rainfall", Icons.Default.Cloud)
    object AddPhoto : Screen("photo", "Photo", Icons.Default.CameraAlt)
    object Reports : Screen("reports", "Reports", Icons.Default.Description)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object Help : Screen("help", "Help", Icons.AutoMirrored.Filled.Help)
    object About : Screen("about", "About", Icons.Default.Info)
    object Contributions : Screen("contributions", "Contributions", Icons.Default.Star)
}

@Composable
fun MainScreen(viewModel: BorewellViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val locationTracker = remember { LocationTracker(context) }

    val user by viewModel.currentUser.collectAsState()
    val isSessionLoading by viewModel.isSessionLoading.collectAsState()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
    var selectedLog by remember { mutableStateOf<BorewellLog?>(null) }

    LaunchedEffect(user, isSessionLoading) {
        if (!isSessionLoading) {
            if (user != null) {
                // Only navigate to Home if we are currently on the Login or SignUp screen
                if (currentScreen == Screen.Login || currentScreen == Screen.SignUp) {
                    currentScreen = Screen.Home
                }
            } else {
                currentScreen = Screen.Login
            }
        }
    }

    if (isSessionLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF004D40))
        }
        return
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            viewModel.startLocationTracking(locationTracker)
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    if (currentScreen == Screen.Login) {
        LoginScreen(
            onLoginAttempt = { email -> 
                if (viewModel.login(email)) {
                    currentScreen = Screen.Home
                    true
                } else {
                    false
                }
            },
            onNavigateToSignUp = { currentScreen = Screen.SignUp }
        )
        return
    }

    if (currentScreen == Screen.SignUp) {
        SignUpScreen(
            onSignUpSuccess = { user ->
                viewModel.signUp(user)
            },
            onBackToLogin = { currentScreen = Screen.Login }
        )
        return
    }

    if (currentScreen == Screen.EditProfile) {
        val user by viewModel.currentUser.collectAsState()
        user?.let {
            EditProfileScreen(
                user = it,
                onSave = { updatedUser ->
                    viewModel.updateProfile(updatedUser)
                    currentScreen = Screen.Profile
                },
                onBack = { currentScreen = Screen.Profile }
            )
        }
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home", fontSize = 10.sp) },
                    selected = currentScreen == Screen.Home,
                    onClick = { currentScreen = Screen.Home }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Place, contentDescription = null) },
                    label = { Text("Map", fontSize = 10.sp) },
                    selected = currentScreen == Screen.Map,
                    onClick = { currentScreen = Screen.Map }
                )
                
                // Emphasized Log Button in Center
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingActionButton(
                        onClick = { currentScreen = Screen.Add },
                        containerColor = Color(0xFF004D40),
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Log", modifier = Modifier.size(24.dp))
                    }
                }

                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                    label = { Text("Guide", fontSize = 10.sp) },
                    selected = currentScreen == Screen.RechargeGuide,
                    onClick = { currentScreen = Screen.RechargeGuide }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profile", fontSize = 10.sp) },
                    selected = currentScreen == Screen.Profile,
                    onClick = { currentScreen = Screen.Profile }
                )
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                Screen.Home -> HomeScreen(
                    viewModel = viewModel,
                    villageName = user?.village ?: "Honnur",
                    onNavigateToLog = { currentScreen = Screen.Add },
                    onNavigateToMap = { currentScreen = Screen.Map },
                    onNavigateToAlerts = { currentScreen = Screen.Alerts },
                    onNavigateToGuide = { currentScreen = Screen.RechargeGuide },
                    onNavigateToInsights = { currentScreen = Screen.Insights },
                    onNavigateToRainfall = { currentScreen = Screen.Rainfall },
                    onNavigateToReports = { currentScreen = Screen.Reports },
                    onNavigateToPhoto = { currentScreen = Screen.AddPhoto },
                    onNavigateToMyLogs = { currentScreen = Screen.MyLogs },
                    onNavigateToLogDetails = { log ->
                        selectedLog = log
                        currentScreen = Screen.BorewellDetails
                    }
                )
                Screen.Map -> WaterMapScreen(
                    viewModel,
                    onBack = { currentScreen = Screen.Home },
                    onNavigateToDetails = { log ->
                        selectedLog = log
                        currentScreen = Screen.BorewellDetails
                    }
                )
                Screen.Add -> BorewellLogScreen(viewModel, onBack = { currentScreen = Screen.Home })
                Screen.Alerts -> AlertsScreen(villageName = user?.village ?: "Honnur")
                Screen.Profile -> {
                    val user by viewModel.currentUser.collectAsState()
                    ProfileScreen(
                        user = user,
                        onNavigateToLogs = { currentScreen = Screen.MyLogs },
                        onNavigateToContributions = { currentScreen = Screen.Contributions },
                        onNavigateToReports = { currentScreen = Screen.Reports },
                        onNavigateToSettings = { currentScreen = Screen.Settings },
                        onNavigateToHelp = { currentScreen = Screen.Help },
                        onNavigateToAbout = { currentScreen = Screen.About },
                        onNavigateToEdit = { currentScreen = Screen.EditProfile },
                        onLogout = { 
                            viewModel.logout()
                            currentScreen = Screen.Login 
                        }
                    )
                }
                Screen.RechargeGuide -> RechargeGuideScreen()
                Screen.Insights -> InsightsScreen(
                    villageName = user?.village ?: "Honnur",
                    onBack = { currentScreen = Screen.Home }
                )
                Screen.MyLogs -> MyLogsScreen(
                    viewModel,
                    onBack = { currentScreen = Screen.Profile },
                    onNavigateToDetails = { log ->
                        selectedLog = log
                        currentScreen = Screen.BorewellDetails
                    }
                )
                Screen.BorewellDetails -> selectedLog?.let { 
                    BorewellDetailsScreen(it, onBack = { currentScreen = Screen.Home }) 
                }
                Screen.Rainfall -> RainfallImpactScreen(onBack = { currentScreen = Screen.Home })
                Screen.AddPhoto -> AddPhotoScreen(onBack = { currentScreen = Screen.Home })
                Screen.Reports -> ReportsScreen(onBack = { currentScreen = Screen.Profile })
                Screen.Settings -> SettingsScreen(onBack = { currentScreen = Screen.Profile })
                Screen.Help -> HelpSupportScreen(onBack = { currentScreen = Screen.Profile })
                Screen.About -> AboutScreen(onBack = { currentScreen = Screen.Profile })
                Screen.Contributions -> ContributionsScreen(
                    villageName = user?.village ?: "Honnur",
                    onBack = { currentScreen = Screen.Profile }
                )
                else -> {}
            }
        }
    }
}
