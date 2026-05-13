package com.example.arogyanidhi

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.maps.android.compose.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// ==========================================
// 1. THEME & COLORS
// ==========================================
val PrimaryBlue = Color(0xFF0277BD)
val SecondaryGreen = Color(0xFF2E7D32)
val BackgroundLight = Color(0xFFF5F5F5)
val SurfaceWhite = Color(0xFFFFFFFF)

// ==========================================
// 2. DATA MODELS
// ==========================================
data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = ""
)

data class Hospital(
    val id: String = "",
    val name: String = "",
    val address: String = "",
    val phone: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val emergencySupport: Boolean = false,
    val availableBeds: Int = 0,
    val schemes: List<String> = emptyList()
)

data class Scheme(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val benefits: String = "",
    val eligibility: String = ""
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

// ==========================================
// 3. VIEWMODELS & REPOSITORIES
// ==========================================
class MainViewModel : ViewModel() {
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()

    var currentUser by mutableStateOf<UserProfile?>(null)
    var hospitals by mutableStateOf<List<Hospital>>(emptyList())
    var schemes by mutableStateOf<List<Scheme>>(emptyList())

    init {
        checkUser()
        loadSampleData()
    }

    private fun checkUser() {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    currentUser = doc.toObject(UserProfile::class.java)
                }
        }
    }

    private fun loadSampleData() {
        // Mock Hospitals for Map & List
        hospitals = listOf(
            Hospital("1", "City General Hospital", "123 Main St", "999-999-9991", 28.6139, 77.2090, true, 45, listOf("Ayushman Bharat", "Senior Citizen Health Scheme")),
            Hospital("2", "CareMax Multi-Speciality", "456 Oak Rd", "999-999-9992", 28.6200, 77.2150, true, 12, listOf("PM-JAY", "Arogya Karnataka")),
            Hospital("3", "LifeLine Clinic", "789 Pine Ave", "999-999-9993", 28.6100, 77.2000, false, 5, listOf("Arogya Karnataka", "Senior Citizen Health Scheme"))
        )

        // Mock Schemes
        schemes = listOf(
            Scheme("s1", "Ayushman Bharat (PM-JAY)", "Free health coverage up to ₹5 Lakhs per family per year.", "₹5 Lakhs health insurance", "BPL Families"),
            Scheme("s2", "Arogya Karnataka", "Universal health coverage for state residents.", "Free treatment at Govt hospitals", "All residents of Karnataka"),
            Scheme("s3", "Senior Citizen Health Scheme", "Special healthcare benefits for elderly citizens.", "Free checkups and discounted medicines", "Age 60+")
        )
    }

    fun logout() {
        auth.signOut()
        currentUser = null
    }
}

// ==========================================
// 4. MAIN ACTIVITY & NAVIGATION
// ==========================================
class MainActivity : ComponentActivity() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = PrimaryBlue,
                    secondary = SecondaryGreen,
                    background = BackgroundLight,
                    surface = SurfaceWhite
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation(fusedLocationClient)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(fusedLocationClient: FusedLocationProviderClient) {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController, viewModel) }
        composable("login") { LoginScreen(navController, viewModel) }
        composable("register") { RegisterScreen(navController, viewModel) }
        composable("dashboard") { MainDashboardWrapper(navController, viewModel, fusedLocationClient) }
        composable("eligibility") { EligibilityScreen(navController) }
    }
}

// ==========================================
// 5. AUTHENTICATION SCREENS
// ==========================================
@Composable
fun SplashScreen(navController: NavController, viewModel: MainViewModel) {
    LaunchedEffect(Unit) {
        delay(2000)
        if (viewModel.auth.currentUser != null) {
            navController.navigate("dashboard") { popUpTo("splash") { inclusive = true } }
        } else {
            navController.navigate("login") { popUpTo("splash") { inclusive = true } }
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(PrimaryBlue), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Favorite, contentDescription = "Logo", tint = Color.White, modifier = Modifier.size(100.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Arogya-Nidhi", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text("Your Healthcare Assistant", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp)
        }
    }
}

@Composable
fun LoginScreen(navController: NavController, viewModel: MainViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Lock, contentDescription = "Login", tint = PrimaryBlue, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("Welcome Back", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if(email.isNotEmpty() && password.isNotEmpty()) {
                    isLoading = true
                    viewModel.auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            isLoading = false
                            if (task.isSuccessful) {
                                navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
                            } else {
                                Toast.makeText(context, "Login Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            else Text("Login", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = { navController.navigate("register") }) {
            Text("Don't have an account? Register")
        }
    }
}

@Composable
fun RegisterScreen(navController: NavController, viewModel: MainViewModel) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        Text("Create Account", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if(email.isNotEmpty() && password.isNotEmpty() && name.isNotEmpty()) {
                    isLoading = true
                    viewModel.auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val uid = task.result.user?.uid ?: ""
                                val user = UserProfile(uid, name, email, phone)
                                viewModel.firestore.collection("users").document(uid).set(user)
                                    .addOnSuccessListener {
                                        isLoading = false
                                        navController.navigate("dashboard") { popUpTo("register") { inclusive = true } }
                                    }
                            } else {
                                isLoading = false
                                Toast.makeText(context, "Registration Failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            else Text("Register", fontSize = 18.sp)
        }
    }
}

// ==========================================
// 6. DASHBOARD & BOTTOM NAVIGATION
// ==========================================
@Composable
fun MainDashboardWrapper(navController: NavController, viewModel: MainViewModel, fusedLocationClient: FusedLocationProviderClient) {
    val bottomNavController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = SurfaceWhite) {
                val currentRoute = bottomNavController.currentBackStackEntryAsState().value?.destination?.route
                NavigationBarItem(
                    selected = currentRoute == "home",
                    onClick = { bottomNavController.navigate("home") },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = currentRoute == "map",
                    onClick = { bottomNavController.navigate("map") },
                    icon = { Icon(Icons.Default.LocationOn, contentDescription = "Map") },
                    label = { Text("Hospitals") }
                )
                NavigationBarItem(
                    selected = currentRoute == "chat",
                    onClick = { bottomNavController.navigate("chat") },
                    icon = { Icon(Icons.Default.MailOutline, contentDescription = "Chat") },
                    label = { Text("AI Assistant") }
                )
                NavigationBarItem(
                    selected = currentRoute == "profile",
                    onClick = { bottomNavController.navigate("profile") },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        },
        floatingActionButton = {
            val context = LocalContext.current
            FloatingActionButton(
                onClick = { Toast.makeText(context, "Emergency SOS Sent!", Toast.LENGTH_LONG).show() },
                containerColor = Color.Red,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Warning, contentDescription = "SOS")
            }
        }
    ) { innerPadding ->
        NavHost(navController = bottomNavController, startDestination = "home", modifier = Modifier.padding(innerPadding)) {
            composable("home") { HomeScreen(navController, viewModel) }
            composable("map") { MapScreen(viewModel, fusedLocationClient) }
            composable("chat") { ChatBotScreen() }
            composable("profile") { ProfileScreen(navController, viewModel) }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Hello, ${viewModel.currentUser?.fullName ?: "User"} \uD83D\uDC4B", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Text("How can we assist your health today?", fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        // Actions Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            DashboardCard(Modifier.weight(1f), "Eligibility Checker", Icons.Default.CheckCircle, PrimaryBlue) {
                navController.navigate("eligibility")
            }
            DashboardCard(Modifier.weight(1f), "Government Schemes", Icons.Default.List, SecondaryGreen) {
                // Navigate to schemes list
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            DashboardCard(Modifier.weight(1f), "Upload Documents", Icons.Default.Build, Color(0xFFF57C00)) {}
            DashboardCard(Modifier.weight(1f), "Saved Schemes", Icons.Default.Favorite, Color(0xFFC2185B)) {}
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Text("Available Schemes", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        
        viewModel.schemes.forEach { scheme ->
            SchemeCard(scheme)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun DashboardCard(modifier: Modifier = Modifier, title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(120.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, color = color, textAlign = TextAlign.Center, fontSize = 14.sp)
        }
    }
}

@Composable
fun SchemeCard(scheme: Scheme) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(scheme.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryBlue)
            Spacer(modifier = Modifier.height(4.dp))
            Text(scheme.description, fontSize = 14.sp, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Eligibility: ${scheme.eligibility}", fontSize = 12.sp, color = SecondaryGreen, fontWeight = FontWeight.Medium)
        }
    }
}

// ==========================================
// 7. ELIGIBILITY CHECKER
// ==========================================
@Composable
fun EligibilityScreen(navController: NavController) {
    var step by remember { mutableStateOf(1) }
    var income by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("APL") } // APL/BPL
    var showResult by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Eligibility Checker") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            if (!showResult) {
                LinearProgressIndicator(progress = step / 3f, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
                Spacer(modifier = Modifier.height(24.dp))
                
                when (step) {
                    1 -> {
                        Text("What is your annual family income?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(value = income, onValueChange = { income = it }, label = { Text("Income (in ₹)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                    2 -> {
                        Text("What is your age?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                    3 -> {
                        Text("Select Card Category", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        Row {
                            RadioButton(selected = category == "APL", onClick = { category = "APL" })
                            Text("APL", modifier = Modifier.align(Alignment.CenterVertically))
                            Spacer(modifier = Modifier.width(16.dp))
                            RadioButton(selected = category == "BPL", onClick = { category = "BPL" })
                            Text("BPL", modifier = Modifier.align(Alignment.CenterVertically))
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = { if (step < 3) step++ else showResult = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text(if (step < 3) "Next" else "Check Eligibility") }
            } else {
                Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = SecondaryGreen, modifier = Modifier.size(80.dp).align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Congratulations!", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                Text("Based on your details, you are eligible for:", color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(24.dp))
                
                SchemeCard(Scheme("1", "Ayushman Bharat", "Health insurance up to ₹5 Lakhs", "₹5 Lakhs Insurance", "BPL Only"))
                
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Back to Dashboard") }
            }
        }
    }
}

// ==========================================
// 8. GOOGLE MAPS (HOSPITALS)
// ==========================================
@SuppressLint("MissingPermission")
@Composable
fun MapScreen(viewModel: MainViewModel, fusedLocationClient: FusedLocationProviderClient) {
    var userLocation by remember { mutableStateOf(LatLng(28.6139, 77.2090)) } // Default Delhi
    val context = LocalContext.current
    var hasLocationPermission by remember { mutableStateOf(false) }
    var selectedHospital by remember { mutableStateOf<Hospital?>(null) } // Tracks clicked hospital

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        hasLocationPermission = isGranted
        if (isGranted) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) userLocation = LatLng(location.latitude, location.longitude)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            hasLocationPermission = true
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) userLocation = LatLng(location.latitude, location.longitude)
            }
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userLocation, 12f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
            onMapClick = { selectedHospital = null } // Close hospital card when clicking elsewhere
        ) {
            viewModel.hospitals.forEach { hospital ->
                Marker(
                    state = MarkerState(position = LatLng(hospital.lat, hospital.lng)),
                    title = hospital.name,
                    snippet = "Click for details",
                    onClick = {
                        selectedHospital = hospital
                        false // Return false so info window also appears naturally
                    }
                )
            }
        }
        
        // overlay search or filter card here if needed
        Card(
            modifier = Modifier.padding(16.dp).fillMaxWidth().align(Alignment.TopCenter),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
        ) {
            Text("Find Nearby Scheme Hospitals", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold, color = PrimaryBlue)
        }

        // Bottom Pop-Up for Hospital Schemes
        AnimatedVisibility(
            visible = selectedHospital != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).fillMaxWidth()
        ) {
            selectedHospital?.let { hospital ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(hospital.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PrimaryBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(hospital.address, fontSize = 14.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("\uD83D\uDECF️ Beds: ${hospital.availableBeds}", fontSize = 14.sp)
                            Text("\uD83D\uDE91 Emergency: ${if(hospital.emergencySupport) "Yes" else "No"}", fontSize = 14.sp, color = if(hospital.emergencySupport) SecondaryGreen else Color.Red)
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text("Available Schemes:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        hospital.schemes.forEach { schemeName ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Scheme", tint = SecondaryGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(schemeName, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. AI CHATBOT
// ==========================================
@Composable
fun ChatBotScreen() {
    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf(ChatMessage("Hello! I am your Arogya-Nidhi AI Assistant. How can I help you regarding health schemes today?", false)) }

    Column(modifier = Modifier.fillMaxSize().background(BackgroundLight)) {
        @OptIn(ExperimentalMaterial3Api::class)
        TopAppBar(title = { Text("AI Assistant") }, colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue, titleContentColor = Color.White))
        
        LazyColumn(modifier = Modifier.weight(1f).padding(16.dp), reverseLayout = true) {
            items(messages.reversed()) { msg ->
                ChatBubble(msg)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
        
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp).background(SurfaceWhite, RoundedCornerShape(24.dp)).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = messageText, onValueChange = { messageText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...") },
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color.Transparent, focusedBorderColor = Color.Transparent)
            )
            IconButton(onClick = {
                if(messageText.isNotBlank()) {
                    val userMsg = messageText
                    messages.add(ChatMessage(userMsg, true))
                    messageText = ""
                    
                    // Simple Rule-Based AI Logic
                    val response = when {
                        userMsg.contains("ayushman", ignoreCase = true) -> "Ayushman Bharat gives you 5 lakh cover. Do you want to check eligibility?"
                        userMsg.contains("hospital", ignoreCase = true) -> "You can check nearby empanelled hospitals in the Map section."
                        userMsg.contains("document", ignoreCase = true) -> "Common documents needed: Aadhaar Card, BPL Card, and Income Certificate."
                        userMsg.contains("hello", ignoreCase = true) || userMsg.contains("hi", ignoreCase = true) -> "Hi there! How can I assist you with your healthcare needs?"
                        else -> "I'm currently a simple assistant. I can answer questions about Ayushman Bharat, documents needed, and nearby hospitals."
                    }
                    messages.add(ChatMessage(response, false))
                }
            }) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = PrimaryBlue)
            }
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .background(if (msg.isUser) PrimaryBlue else Color(0xFFE0E0E0), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Text(msg.text, color = if (msg.isUser) Color.White else Color.Black)
        }
    }
}

// ==========================================
// 10. PROFILE SCREEN
// ==========================================
@Composable
fun ProfileScreen(navController: NavController, viewModel: MainViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(32.dp))
        Icon(Icons.Default.Person, contentDescription = "Profile", modifier = Modifier.size(100.dp).background(Color.LightGray, CircleShape).padding(16.dp), tint = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(viewModel.currentUser?.fullName ?: "User Name", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(viewModel.currentUser?.email ?: "user@example.com", fontSize = 16.sp, color = Color.Gray)
        Text(viewModel.currentUser?.phone ?: "+91-0000000000", fontSize = 16.sp, color = Color.Gray)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProfileOption(Icons.Default.Build, "My Documents")
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                ProfileOption(Icons.Default.Favorite, "Saved Schemes")
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                ProfileOption(Icons.Default.Settings, "Settings")
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        OutlinedButton(
            onClick = {
                viewModel.logout()
                navController.navigate("login") { popUpTo(0) }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
        ) {
            Text("Logout")
        }
    }
}

@Composable
fun ProfileOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable {}.padding(vertical = 8.dp)) {
        Icon(icon, contentDescription = title, tint = PrimaryBlue)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, fontSize = 16.sp)
        Spacer(modifier = Modifier.weight(1f))
        Icon(Icons.Default.ArrowForward, contentDescription = "Go", tint = Color.Gray)
    }
}
