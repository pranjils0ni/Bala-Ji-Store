package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.Customer
import com.example.data.models.Transaction
import com.example.ui.StoreViewModel
import com.example.ui.CustomerDebtInfo
import com.example.ui.DashboardMetrics
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.CreditRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.PendingYellow
import com.example.ui.theme.MainSaffron
import com.example.ui.theme.DarkSaffron
import com.example.ui.theme.SandAccent
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    private val viewModel: StoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AppNavigationContent(viewModel)
                    }
                }
            }
        }
    }
}

// Global date formatter that is fully compatible
fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun AppNavigationContent(viewModel: StoreViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Observe onboarding messages to display beautiful modal alerts
    val onboardingMsg by viewModel.onboardingStatusMessage.collectAsStateWithLifecycle()
    if (onboardingMsg != null) {
        Dialog(onDismissRequest = { viewModel.clearOnboardingMessage() }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .border(1.dp, MainSaffron, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MainSaffron.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = "Pending",
                            tint = MainSaffron,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "रजिस्ट्रेशन प्रोसेस में है!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainSaffron,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = onboardingMsg ?: "",
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.clearOnboardingMessage() },
                        colors = ButtonDefaults.buttonColors(containerColor = MainSaffron),
                        modifier = Modifier.fillMaxWidth().testTag("close_onboarding_popup_btn")
                    ) {
                        Text("ठीक है (OK)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            "LOGIN" -> LoginScreen(viewModel)
            "ADMIN_MAIN" -> AdminMainScreen(viewModel)
            "CUSTOMER_DASHBOARD" -> CustomerDashboardScreen(viewModel)
            else -> LoginScreen(viewModel)
        }
    }
}

// --- LOGIN SCREEN ---
@Composable
fun LoginScreen(viewModel: StoreViewModel) {
    val context = LocalContext.current
    var isAdminMode by remember { mutableStateOf(false) } // false = worker, true = Dilip
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    // Register parameters
    var showRegisterModal by remember { mutableStateOf(false) }

    val loginError by viewModel.loginError.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MainSaffron.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Store App Logo & Title
        Box(
            modifier = Modifier
                .size(90.dp)
                .shadow(6.dp, CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(MainSaffron, DarkSaffron)
                    ), CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Store,
                contentDescription = "Store Logo",
                tint = Color.White,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "श्री बालाजी स्टोर",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = DarkSaffron,
            textAlign = TextAlign.Center
        )

        Text(
            text = "SHREE BALAJI STORE",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "डिजिटल क्रेडिट खाता बही (Khata System)\nमालिक: दिलीप चौधरी",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Segmented Tab Select for Login Mode (Worker vs Owner)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isAdminMode) MainSaffron else Color.Transparent)
                        .clickable {
                            isAdminMode = false
                            username = ""
                            password = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Badge,
                            contentDescription = "Worker",
                            tint = if (!isAdminMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "श्रमिक (Worker)",
                            fontWeight = FontWeight.Bold,
                            color = if (!isAdminMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isAdminMode) DarkSaffron else Color.Transparent)
                        .clickable {
                            isAdminMode = true
                            // Prepopulate for very easy demoing
                            username = "dilip"
                            password = "balaji99"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = if (isAdminMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "मालिक (Owner)",
                            fontWeight = FontWeight.Bold,
                            color = if (isAdminMode) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Credentials Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = if (isAdminMode) "एडमिन सुरक्षा लॉगिन" else "श्रमिक डिजिटल लॉगिन",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (isAdminMode) DarkSaffron else MainSaffron,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // ID input
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(if (isAdminMode) "एडमिन ID" else "बिल नंबर या यूज़र ID") },
                    placeholder = { Text(if (isAdminMode) "dilip" else "उदा: 051 या ramesh51") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input"),
                    leadingIcon = {
                        Icon(
                            imageVector = if (isAdminMode) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                            contentDescription = "User info"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isAdminMode) DarkSaffron else MainSaffron,
                        focusedLabelColor = if (isAdminMode) DarkSaffron else MainSaffron
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Password input
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("पासवर्ड (Password)") },
                    placeholder = { Text(if (isAdminMode) "balaji99" else "कस्टमर पासवर्ड दर्ज करें") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = "Lock") },
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (isPasswordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isAdminMode) DarkSaffron else MainSaffron,
                        focusedLabelColor = if (isAdminMode) DarkSaffron else MainSaffron
                    )
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error",
                            tint = CreditRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = loginError ?: "",
                            color = CreditRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Submit Button
                Button(
                    onClick = {
                        if (username.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "कृपया संपूर्ण क्रेडेंशियल्स दर्ज करें!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.login(username, password, isAdminMode)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAdminMode) DarkSaffron else MainSaffron
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_submit_btn")
                ) {
                    Text(
                        text = if (isAdminMode) "एडमिन पैनल चालू करें" else "खाता इतिहास देखें",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!isAdminMode) {
            // New Worker Sign up Journey Button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, MainSaffron.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRegisterModal = true }
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HowToReg,
                            contentDescription = "Register",
                            tint = MainSaffron,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "नया ग्राहक रजिस्ट्रेशन अर्ज भरें",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainSaffron
                        )
                    }
                    Text(
                        "रजिस्टर होने के बाद दिलीप चौधरी आपका पासवर्ड सेट करेंगे",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(top = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Admin Demo Helper text to avoid confusion
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Hint",
                        tint = DarkSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "टेस्ट करने के लिए एडमिन आईडी: dilip और पासवर्ड: balaji99 पहले से ही भरा हुआ है।",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Worker Registration full modal dialog
        if (showRegisterModal) {
            OnboardingRegisterDialog(
                viewModel = viewModel,
                onDismiss = { showRegisterModal = false }
            )
        }
    }
}

// Onboarding Form Dialog (Journey 1)
@Composable
fun OnboardingRegisterDialog(viewModel: StoreViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var aadhar by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "ग्राहक रजिस्ट्रेशन फॉर्म",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkSaffron
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp), color = MainSaffron.copy(alpha = 0.2f))

                Text(
                    "अपनी बुनियादी दुकान जानकारी भरें। दिलीप भाई द्वारा मंज़ूर होने के बाद आपका खाता चालू हो जाएगा।",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // 1. Full name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("कस्टमर का नाम (Full Name) *") },
                    placeholder = { Text("उदा: रमेश शर्मा") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_name_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 2. Phone
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.all { char -> char.isDigit() }) phone = it },
                    label = { Text("मोबाइल नंबर (Mobile No.) *") },
                    placeholder = { Text("१० अंकों का नंबर") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_phone_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("ईमेल ID (Email ID) *") },
                    placeholder = { Text("example@gmail.com") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_email_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Aadhar Number
                OutlinedTextField(
                    value = aadhar,
                    onValueChange = { aadhar = it },
                    label = { Text("आधार कार्ड नंबर (Aadhar No.) *") },
                    placeholder = { Text("उदा: 1234-5678-9012") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_aadhar_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 5. Domestic Address
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("स्थायी पता (Residential Address) *") },
                    placeholder = { Text("क्वार्टर नंबर या अस्थायी कैंप का पता") },
                    modifier = Modifier.fillMaxWidth().height(80.dp).testTag("reg_address_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 6. Working Company Name
                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("आप किस कंपनी में काम करते हैं? (Company) *") },
                    placeholder = { Text("उदा: L&T Construction / Ultratech") },
                    modifier = Modifier.fillMaxWidth().testTag("reg_company_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Validation & Submit
                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank() || email.isBlank() || aadhar.isBlank() || address.isBlank() || companyName.isBlank()) {
                            Toast.makeText(context, "कृपया सभी अनिवार्य फील्ड (*) भरें!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.registerCustomerFromForm(name, phone, email, aadhar, address, companyName)
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainSaffron),
                    modifier = Modifier.fillMaxWidth().testTag("reg_submit_btn")
                ) {
                    Text("रजिस्ट्रेशन सबमिट करें (Apply Now)", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("रद्द करें")
                }
            }
        }
    }
}


// --- ADMIN SYSTEM SCREEN (Dilip Choudhary Panel) ---
@Composable
fun AdminMainScreen(viewModel: StoreViewModel) {
    val sidebarSection by viewModel.adminSidebarSection.collectAsStateWithLifecycle()
    val searchedCustomer by viewModel.searchedCustomer.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Core Web-inspired Sidebar / Header Navigation Row
        AdminTopSection(viewModel)

        // Main dynamic section switcher
        Box(modifier = Modifier.weight(1f)) {
            // First Priority: If a specific customer is actively searched via Bill Number, override and display their ledger page!
            if (searchedCustomer != null) {
                CustomerLedgerAdminPage(viewModel)
            } else {
                when (sidebarSection) {
                    "DASHBOARD" -> AdminDashboardSection(viewModel)
                    "APPROVE" -> AdminApproveQueueSection(viewModel)
                    "NEW_REG" -> AdminDirectAddSection(viewModel)
                    "PROBLEM_BOX" -> AdminProblemBoxSection(viewModel)
                    else -> AdminDashboardSection(viewModel)
                }
            }
        }
    }
}

@Composable
fun AdminTopSection(viewModel: StoreViewModel) {
    val sidebarSection by viewModel.adminSidebarSection.collectAsStateWithLifecycle()
    val searchInput by viewModel.searchBillInput.collectAsStateWithLifecycle()
    val searchError by viewModel.searchedCustomerError.collectAsStateWithLifecycle()
    val pendingCount by viewModel.pendingRegistrations.collectAsStateWithLifecycle()
    val disputesCount by viewModel.allDisputes.collectAsStateWithLifecycle()

    val disputesActive = disputesCount.filter { !it.isResolved }.size
    val pendingActive = pendingCount.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(DarkSaffron, MainSaffron)
                ),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
            .padding(bottom = 16.dp, top = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "श्री बालाजी स्टोर (एडमिन)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ID: 001-ADMIN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ONLINE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            // Logout Button
            IconButton(
                onClick = { viewModel.logout() },
                modifier = Modifier.testTag("admin_logout_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Logout",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Enter Bill Number Direct Search Card (Requested: Admin login first requirement)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp, RoundedCornerShape(16.dp))
                .border(2.dp, Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = DarkSaffron,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = searchInput,
                    onValueChange = { viewModel.updateSearchBillInput(it) },
                    placeholder = { Text("ग्राहक का बिल नंबर दर्ज करें (उदा. 051)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bill_search_input"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedLabelColor = Color.Black
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Button(
                    onClick = { viewModel.searchBillNumber() },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSaffron),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("bill_search_submit_btn")
                ) {
                    Text("Go", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (searchError != null) {
            Text(
                text = searchError ?: "",
                color = Color.Yellow,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp, start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Row for Sidebar Tab Selections
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdminTabChip(
                label = "डैशबोर्ड इतिहास",
                icon = Icons.Default.TrendingUp,
                selected = sidebarSection == "DASHBOARD",
                badgeCount = 0,
                onClick = { viewModel.selectAdminSidebar("DASHBOARD") }
            )

            AdminTabChip(
                label = "पेंडिंग अर्जियां",
                icon = Icons.Default.GroupAdd,
                selected = sidebarSection == "APPROVE",
                badgeCount = pendingActive,
                onClick = { viewModel.selectAdminSidebar("APPROVE") }
            )

            AdminTabChip(
                label = "नया ग्राहक जोड़ें",
                icon = Icons.Default.PersonAdd,
                selected = sidebarSection == "NEW_REG",
                badgeCount = 0,
                onClick = { viewModel.selectAdminSidebar("NEW_REG") }
            )

            AdminTabChip(
                label = "प्रॉब्लम बॉक्स",
                icon = Icons.Default.NotificationImportant,
                selected = sidebarSection == "PROBLEM_BOX",
                badgeCount = disputesActive,
                onClick = { viewModel.selectAdminSidebar("PROBLEM_BOX") }
            )
        }
    }
}

@Composable
fun AdminTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) Color.White else Color.White.copy(alpha = 0.2f),
        contentColor = if (selected) DarkSaffron else Color.White,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.5f),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, fontSize = 13.sp, fontWeight = FontWeight.Bold)

            // Optional badge counts
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .background(CreditRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// 1. ADMIN DASHBOARD SECTION
@Composable
fun AdminDashboardSection(viewModel: StoreViewModel) {
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val debtorsList by viewModel.customerDebtList.collectAsStateWithLifecycle()
    val disputesList by viewModel.allDisputes.collectAsStateWithLifecycle()
    val unresolvedDisputes = disputesList.filter { !it.isResolved }

    var selectedIntervalState by remember { mutableStateOf("TOTAL") } // "TODAY", "7DAYS", "30DAYS", "TOTAL"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // INTERVAL TAB SELECTOR
        item {
            ScrollableRowIntervalSelector(
                selectedInterval = selectedIntervalState,
                onSelected = { selectedIntervalState = it }
            )
        }

        // CURRENT REVENUE ACCORDING TO INTERVAL SELECTOR
        item {
            val (creditSum, paymentSum, labelText) = when (selectedIntervalState) {
                "TODAY" -> Triple(metrics.todayCredit, metrics.todayPayment, "आज का दिन (Today's)")
                "7DAYS" -> Triple(metrics.sevenDaysCredit, metrics.sevenDaysPayment, "पिछले ७ दिनों का (Last 7 Days)")
                "30DAYS" -> Triple(metrics.thirtyDaysCredit, metrics.thirtyDaysPayment, "पिछले ३० दिनों का (Last 30 Days)")
                else -> Triple(metrics.totalCredit, metrics.totalPayment, "कुल लाइफटाइम (Total Lifetime)")
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "$labelText बही-विवरण",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkSaffron,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Total Credited sales this period
                        Column(
                            modifier = Modifier
                                .weight(1.5f)
                                .background(CreditRed.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .border(1.dp, CreditRed.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text("उधार दिया माल (+)", fontSize = 11.sp, color = CreditRed, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("₹ $creditSum", fontSize = 18.sp, fontWeight = FontWeight.Black, color = CreditRed)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = 0.65f,
                                color = CreditRed,
                                trackColor = CreditRed.copy(alpha = 0.15f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }

                        // Total collected payments this period
                        Column(
                            modifier = Modifier
                                .weight(1.5f)
                                .background(SuccessGreen.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .border(1.dp, SuccessGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text("नगद प्राप्त भुगतान (-)", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("₹ $paymentSum", fontSize = 18.sp, fontWeight = FontWeight.Black, color = SuccessGreen)
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = 0.85f,
                                color = SuccessGreen,
                                trackColor = SuccessGreen.copy(alpha = 0.15f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }
        }

        // CRITICAL HIGH CONTRAST OUTSTANDING CREDIT SUM CARD OVER ALL TIMES
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, CreditRed, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PriorityHigh,
                            contentDescription = "Alert",
                            tint = CreditRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "कुल बकाया उधारी राशि (Total Outstanding Outstandings)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CreditRed
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "₹ ${metrics.totalOutstanding}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CreditRed
                    )
                    Text(
                        text = "ये सभी श्रमिकों की कुल उधारी मिलाकर बकाया राशि है।",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // SPECIAL MONTHLY DIARY MONITOR (Requested: summary calculation of credit given vs collection)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, MainSaffron.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Month Tracker",
                            tint = MainSaffron
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "इस चालू महीने का जमा-खर्च (This Month's Tracker)",
                            fontWeight = FontWeight.Bold,
                            color = DarkSaffron,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Dilip Choudhary, इस महीने का कुल सामूहिक डेटा नीचे दिया गया है:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 1. Credit item given this month
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("कुल सामान क्रेडिट दिया इस महीने:", fontSize = 13.sp)
                        Text("₹ ${metrics.thisMonthCreditGiven}", fontWeight = FontWeight.Bold, color = CreditRed)
                    }

                    // 2. Collection got this month
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("कुल नगद प्राप्त पेमेंट इस महीने:", fontSize = 13.sp)
                        Text("₹ ${metrics.thisMonthPaymentsRecv}", fontWeight = FontWeight.Bold, color = SuccessGreen)
                    }

                    Divider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                    // 3. Pending payment of this month
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("इस महीने की मिलने वाली बाकी राशि:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("₹ ${metrics.thisMonthPendingToCollect}", fontWeight = FontWeight.ExtraBold, color = DarkSaffron)
                    }
                }
            }
        }

        // High Density Alert: Problem Box Indicator
        if (unresolvedDisputes.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectAdminSidebar("PROBLEM_BOX") }
                        .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFFF59E0B), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unresolvedDisputes.size.toString(),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "प्रॉब्लम बॉक्स (Problem Box UPDATE)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78350F)
                            )
                            Text(
                                text = "अंतिम प्राप्त शिकायत: \"${unresolvedDisputes.lastOrNull()?.comment ?: "लेंन-देन डिफरेंस"}\"",
                                fontSize = 10.sp,
                                color = Color(0xFFB45309),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Open Problem Box",
                            tint = Color(0xFFF59E0B)
                        )
                    }
                }
            }
        }

        // HEADER FOR TOP DEBTORS LIST (Highest to lowest outstanding logic)
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ListAlt,
                        contentDescription = "List Icon",
                        tint = DarkSaffron,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "सभी ग्राहक (उधारी के घटते क्रम में)",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "${debtorsList.size} एक्टिव ग्राहक",
                    fontSize = 12.sp,
                    color = MainSaffron,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (debtorsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("कोई एक्टिव ग्राहक रिकॉर्ड नहीं मिला!", color = Color.Gray)
                }
            }
        } else {
            items(debtorsList) { debtInfo ->
                CustomerDebtCard(
                    debtInfo = debtInfo,
                    onOpenLedger = {
                        viewModel.updateSearchBillInput(debtInfo.customer.billNumber.toString())
                        viewModel.searchBillNumber()
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ScrollableRowIntervalSelector(selectedInterval: String, onSelected: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val intervals = listOf(
            Pair("TODAY", "आज का"),
            Pair("7DAYS", "७ दिन"),
            Pair("30DAYS", "३० दिन"),
            Pair("TOTAL", "लाइफटाइम (Total)")
        )

        intervals.forEach { (key, titleName) ->
            FilterChip(
                selected = selectedInterval == key,
                onClick = { onSelected(key) },
                label = { Text(titleName, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DarkSaffron,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun CustomerDebtCard(debtInfo: CustomerDebtInfo, onOpenLedger: () -> Unit) {
    val bNum = debtInfo.customer.getFormattedBillNumber()
    val hash = bNum.hashCode()
    val (bgColor, txtColor) = when (Math.abs(hash) % 5) {
        0 -> Pair(Color(0xFFFFEDD5), Color(0xFFC2410C)) // orange
        1 -> Pair(Color(0xFFDBEAFE), Color(0xFF1D4ED8)) // blue
        2 -> Pair(Color(0xFFF3E8FF), Color(0xFF7E22CE)) // purple
        3 -> Pair(Color(0xFFD1FAE5), Color(0xFF047857)) // emerald
        else -> Pair(Color(0xFFFFE4E6), Color(0xFFBE123C)) // rose
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenLedger() }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // High Density Avatar rounded-lg badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(bgColor, RoundedCornerShape(10.dp))
                    .border(1.dp, txtColor.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = bNum,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = txtColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = debtInfo.customer.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${debtInfo.customer.companyName} | Ph: ${debtInfo.customer.phone}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹ ${debtInfo.outstanding}",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = if (debtInfo.outstanding > 0) CreditRed else SuccessGreen
                )
                Text(
                    text = if (debtInfo.outstanding > 0) "बकाया जमा" else "चुक्ता खाता",
                    fontSize = 9.sp,
                    color = if (debtInfo.outstanding > 0) CreditRed.copy(alpha = 0.8f) else SuccessGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Details",
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

// 2. ADMIN APPROVAL QUEUE SECTION (Approving Onboardings)
@Composable
fun AdminApproveQueueSection(viewModel: StoreViewModel) {
    val pendingList by viewModel.pendingRegistrations.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var customerToApprove by remember { mutableStateOf<Customer?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AssignmentLate,
                contentDescription = "Pending Approval",
                tint = MainSaffron
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "अधूरी ग्राहक अर्जियां (Approve Registrations)",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "ये वे ग्राहक हैं जिन्होंने ऐप के माध्यम से अपना नया रजिस्ट्रेशन भेजा है। दिलीप भाई, इन्हें अप्रूव करके आईडी क्रेडेंशियल्स असाइन करें।",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (pendingList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CheckBox,
                        contentDescription = "All done",
                        tint = SuccessGreen,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "रजिस्ट्रेशन की कोई भी अर्जी पेंडिंग नहीं है !",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(pendingList) { customer ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // User meta details
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    customer.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Surface(
                                    color = PendingYellow.copy(alpha = 0.15f),
                                    contentColor = DarkSaffron,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "एक नई अर्जी",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("फ़ोन: ${customer.phone}", fontSize = 13.sp)
                            Text("ईमेल: ${customer.email}", fontSize = 13.sp)
                            Text("आधार नंबर: ${customer.aadharNumber}", fontSize = 13.sp)
                            Text("स्थायी पता: ${customer.address}", fontSize = 13.sp)
                            Text("कार्यरत कंपनी: ${customer.companyName}", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { customerToApprove = customer },
                                colors = ButtonDefaults.buttonColors(containerColor = MainSaffron),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("approve_action_trigger_btn")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Check, contentDescription = "Accept")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("आईडी/पासवर्ड देकर अप्रूव करें", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Approval set credentials Dialog
        if (customerToApprove != null) {
            val selectedCust = customerToApprove!!
            Dialog(onDismissRequest = { customerToApprove = null }) {
                var newUsername by remember { mutableStateOf(selectedCust.name.filter { it.isLetter() }.take(6).lowercase() + "51") }
                var newPassword by remember { mutableStateOf("shree123") }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "क्रेडेंशियल्स असाइन करें",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkSaffron
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "कस्टमर: ${selectedCust.name}\nकंपनी: ${selectedCust.companyName}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )

                        Divider(modifier = Modifier.padding(vertical = 12.dp))

                        // Custom Login ID
                        OutlinedTextField(
                            value = newUsername,
                            onValueChange = { newUsername = it },
                            label = { Text("कस्टमर लॉगिन यूज़र ID *") },
                            placeholder = { Text("उदा: ramesh51") },
                            modifier = Modifier.fillMaxWidth().testTag("new_assigned_username")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Custom Password ONLY set by Dilip Choudhary
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            label = { Text("सुरक्षित पासवर्ड *") },
                            placeholder = { Text("उदा: balaji123") },
                            modifier = Modifier.fillMaxWidth().testTag("new_assigned_password")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { customerToApprove = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("रद्द करें")
                            }

                            Button(
                                onClick = {
                                    if (newUsername.isBlank() || newPassword.isBlank()) {
                                        Toast.makeText(context, "क्रेडेन्शियल्स खाली नहीं रख सकते!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.approveRegistration(
                                            customer = selectedCust,
                                            adminSuppliedUsername = newUsername,
                                            adminSuppliedPassword = newPassword
                                        )
                                        customerToApprove = null
                                        Toast.makeText(context, "${selectedCust.name} का खात्ता अप्रूव होकर चालू हो गया!", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                modifier = Modifier.weight(1.5f).testTag("confirm_approval_action_btn")
                            ) {
                                Text("खाता चालू करें", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. ADMIN DIRECT ONBOARD/ADD CLIENT
@Composable
fun AdminDirectAddSection(viewModel: StoreViewModel) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var aadhar by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.PersonAddAlt1,
                contentDescription = "Direct register icon",
                tint = MainSaffron
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "नया एक्टिव ग्राहक जोड़ें (New Registration)",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "इस फार्म की मदद से दिलीप चौधरी सीधे किसी श्रमिक का विवरण भरकर उसका डिजिटल खाता तुरंत चालू कर सकते हैं।",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            lineHeight = 16.sp
        )

        Divider(modifier = Modifier.padding(vertical = 12.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("श्रमिक / ग्राहक का नाम *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Phone & Email
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.all { char -> char.isDigit() }) phone = it },
                    label = { Text("मोबाइल नंबर *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("ईमेल ID *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Aadhar & Company
                OutlinedTextField(
                    value = aadhar,
                    onValueChange = { aadhar = it },
                    label = { Text("आधार नंबर (12-digit) *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("वर्किंग कंपनी (कंपनी का नाम) *") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("स्थायी निवास पता *") },
                    modifier = Modifier.fillMaxWidth().height(70.dp)
                )

                Divider(modifier = Modifier.padding(vertical = 16.dp))

                Text(
                    "सुरक्षा लॉगिन क्रेडेंशियल्स",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DarkSaffron,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Login ID (Username)
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("यूज़र लॉगिन ID *") },
                    placeholder = { Text("उदा: suresh54") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("खाता पासवर्ड *") },
                    placeholder = { Text("उदा: suresh123") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank() || email.isBlank() || aadhar.isBlank() || companyName.isBlank() || address.isBlank() || username.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "कृपया संपूर्ण जानकारी भरें!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.createCustomerDirectly(
                                name = name,
                                phone = phone,
                                email = email,
                                aadhar = aadhar,
                                address = address,
                                companyName = companyName,
                                usernameSet = username,
                                passwordSet = password
                            )
                            Toast.makeText(context, "$name का डिजिटल ख़ाता थेट एक्टिवेट हो गया है!", Toast.LENGTH_LONG).show()
                            // Clear inputs
                            name = ""
                            phone = ""
                            email = ""
                            aadhar = ""
                            address = ""
                            companyName = ""
                            username = ""
                            password = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("ग्राहक थेट एक्टिवेट करें", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 4. ADMIN PROBLEM BOX (Dispute Log review)
@Composable
fun AdminProblemBoxSection(viewModel: StoreViewModel) {
    val disputesList by viewModel.allDisputes.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.NotificationImportant,
                contentDescription = "Alerts",
                tint = CreditRed
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "प्रॉब्लम बॉक्स (Disputes Panel)",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "जब ग्राहक को अपने खाते में किसी लेंन-देन पर संदेह होता है, तो वह वहां से शिकायत दर्ज करता है। वे यहाँ शिकायत देख कर उनका समाधान कर सकते हैं।",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            lineHeight = 16.sp
        )

        Divider(modifier = Modifier.padding(vertical = 12.dp))

        val pendingDisputes = disputesList.filter { !it.isResolved }

        if (pendingDisputes.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Mood,
                        contentDescription = "Happy",
                        tint = SuccessGreen,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "प्रॉब्लम बॉक्स खाली है! कोई भी शिकायत पेंडिंग नहीं है।",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pendingDisputes) { disp ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CreditRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Dispute Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = disp.customerName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "बिल नंबर: ${String.format("%03d", disp.customerBillNumber)}",
                                        fontSize = 11.sp,
                                        color = MainSaffron,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                ActionChipDispute(isResolved = disp.isResolved)
                            }

                            Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                            // Dispute Details
                            Text(
                                text = "शिकायत का विवरण (Comments):",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "“${disp.comment}”",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "शिकायत का समय: ${formatTimestamp(disp.timestamp)}",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = {
                                    viewModel.resolveDispute(disp.id)
                                    Toast.makeText(context, "विवाद का निपटारा किया गया!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Beenhere, contentDescription = "Resolve", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("विवाद का निपटारा करें (Resolve & Close)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionChipDispute(isResolved: Boolean) {
    Surface(
        color = if (isResolved) SuccessGreen.copy(alpha = 0.15f) else CreditRed.copy(alpha = 0.15f),
        contentColor = if (isResolved) SuccessGreen else CreditRed,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(if (isResolved) SuccessGreen else CreditRed, CircleShape)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isResolved) "हल हो गया" else "गड़बड़ी शिकायत",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// --- ADMIN ACTION ON INDIVIDUAL LEDGER/ACCOUNT ---
@Composable
fun CustomerLedgerAdminPage(viewModel: StoreViewModel) {
    val context = LocalContext.current
    val customer by viewModel.searchedCustomer.collectAsStateWithLifecycle()
    val ledger by viewModel.customerLedger.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("CREDIT") } // "CREDIT" (add credit item), "PAYMENT" (repayment collection)

    // Form items
    var description by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }

    if (customer == null) return
    val cust = customer!!

    val totalCredit = ledger.filter { it.type == "ITEM" }.sumOf { it.amount }
    val totalPaid = ledger.filter { it.type == "PAYMENT" }.sumOf { it.amount }
    val outstanding = totalCredit - totalPaid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Go back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { viewModel.clearSearchedCustomer() },
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Go back", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("वापस (Main Panel)")
                }
            }

            Text(
                text = "बिल # ${cust.getFormattedBillNumber()}",
                fontWeight = FontWeight.Bold,
                color = DarkSaffron,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Worker Summary Info Profile Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MainSaffron.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(DarkSaffron.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBox, contentDescription = "Worker", tint = DarkSaffron)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(cust.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "कंपनी: ${cust.companyName} | फ़ोन: ${cust.phone}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("कुल उधारी खाता शेष (Current Balance due):", fontSize = 11.sp, color = Color.Gray)
                        Text(
                            text = "₹ $outstanding",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (outstanding > 0) CreditRed else SuccessGreen
                        )
                    }

                    Surface(
                        color = if (outstanding > 0) CreditRed.copy(alpha = 0.1f) else SuccessGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.border(1.dp, if (outstanding > 0) CreditRed else SuccessGreen, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = if (outstanding > 0) "उधारी बकाया है" else "खाता साफ़ है",
                            color = if (outstanding > 0) CreditRed else SuccessGreen,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // DOUBLE ACTION BOX SYSTEM (Add Item Credit vs Add payment Repayment)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                TabRow(
                    selectedTabIndex = if (activeTab == "CREDIT") 0 else 1,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    contentColor = DarkSaffron
                ) {
                    Tab(
                        selected = activeTab == "CREDIT",
                        onClick = { activeTab = "CREDIT"; description = ""; amountStr = "" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AddShoppingCart, contentDescription = "Credit", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("सामान उधार दें (+ ID)", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeTab == "PAYMENT",
                        onClick = { activeTab = "PAYMENT"; description = "नगद प्राप्त भुगतान"; amountStr = "" },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Payments, contentDescription = "Repay", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("भुगतान जमा करें (- Pay)", fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (activeTab == "CREDIT") "सामान का विवरण व उधारी जोड़ें" else "श्रमिक भुगतान जमा करें",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 1. Transaction description
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(if (activeTab == "CREDIT") "सामान एवं मात्रा विवरण *" else "भुगतान टिप्पणी/विवरण *") },
                        placeholder = { Text(if (activeTab == "CREDIT") "उदा: घी २ किलो, फॉर्चून तेल 3ली, चायपत्ती" else "उदा: सैलरी द्वारा पेमेंट, आंशिक पेमेंट") },
                        modifier = Modifier.fillMaxWidth().testTag("tx_desc_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Transaction Amount
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amountStr = it },
                        label = { Text("कुल राशि (₹ रुपए में) *") },
                        placeholder = { Text("उदा: 480") },
                        modifier = Modifier.fillMaxWidth().testTag("tx_amount_input"),
                        leadingIcon = { Text("₹", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull()
                            if (description.isBlank() || amt == null || amt <= 0) {
                                Toast.makeText(context, "कृपया वैध विवरण और राशि भरें!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.addLedgerEntry(
                                    billNo = cust.billNumber,
                                    type = if (activeTab == "CREDIT") "ITEM" else "PAYMENT",
                                    description = description,
                                    amount = amt
                                )
                                Toast.makeText(context, "डिजिटल खाता बही अपडेट की गई!", Toast.LENGTH_SHORT).show()
                                description = if (activeTab == "CREDIT") "" else "नगद प्राप्त भुगतान"
                                amountStr = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeTab == "CREDIT") CreditRed else SuccessGreen
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tx_submit_btn")
                    ) {
                        Text(
                            text = if (activeTab == "CREDIT") "खाता में उधारी जोड़ें" else "खाता में जमा करें",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // LEDGER HISTORY ROWS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "लेंन-देन का इतिहास (Ledger History)",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                "${ledger.size} प्रविष्टियां",
                fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (ledger.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("इस ग्राहक का कोई लेन-देन इतिहास नहीं है!", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            ledger.forEach { tx ->
                LedgerRowView(
                    tx = tx,
                    isAdmin = true,
                    onDelete = {
                        viewModel.deleteTransaction(tx)
                        Toast.makeText(context, "लेनदेन डिलीट किया गया!", Toast.LENGTH_SHORT).show()
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}


// Shared transaction list row view modifier
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LedgerRowView(
    tx: Transaction,
    isAdmin: Boolean,
    onDelete: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = { onLongClick() }
            )
            .border(
                1.dp,
                if (tx.type == "ITEM") CreditRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f),
                RoundedCornerShape(10.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circle Badge type
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (tx.type == "ITEM") CreditRed.copy(alpha = 0.12f) else SuccessGreen.copy(alpha = 0.12f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (tx.type == "ITEM") Icons.Default.ShoppingCart else Icons.Default.Paid,
                        contentDescription = tx.type,
                        tint = if (tx.type == "ITEM") CreditRed else SuccessGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = tx.description,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatTimestamp(tx.timestamp),
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (tx.type == "ITEM") "- ₹ ${tx.amount}" else "+ ₹ ${tx.amount}",
                    color = if (tx.type == "ITEM") CreditRed else SuccessGreen,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    textAlign = TextAlign.End
                )

                if (isAdmin) {
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Delete",
                            tint = CreditRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}


// --- 4. CUSTOMER VIEW DASHBOARD PANEL ---
@Composable
fun CustomerDashboardScreen(viewModel: StoreViewModel) {
    val context = LocalContext.current
    val customer by viewModel.currentUser.collectAsStateWithLifecycle()
    val ledger by viewModel.customerLedger.collectAsStateWithLifecycle()

    var showDisputeModal by remember { mutableStateOf(false) }
    var selectedDisputeTx by remember { mutableStateOf<Transaction?>(null) }
    var disputeComment by remember { mutableStateOf("") }

    // Toggle for testing 15th payment reminder popup/banner
    var simulate15thDay by remember { mutableStateOf(false) }

    if (customer == null) return
    val cust = customer!!

    val totalCredit = ledger.filter { it.type == "ITEM" }.sumOf { it.amount }
    val totalPaid = ledger.filter { it.type == "PAYMENT" }.sumOf { it.amount }
    val outstanding = totalCredit - totalPaid

    // Actual calendar 15th calculation
    val todayCalendar = Calendar.getInstance()
    val is15thActual = todayCalendar.get(Calendar.DAY_OF_MONTH) == 15
    val showPaymentReminderBanner = is15thActual || simulate15thDay

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Customer panel header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "डिजिटल खाता लॉग",
                    fontSize = 14.sp,
                    color = MainSaffron,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    "SHREE BALAJI STORE",
                    fontSize = 18.sp,
                    color = DarkSaffron,
                    fontWeight = FontWeight.Black
                )
            }

            IconButton(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .testTag("customer_logout_btn")
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Log out", tint = DarkSaffron)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Worker Personal Meta Data Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MainSaffron.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MainSaffron.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cust.getFormattedBillNumber(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = DarkSaffron
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(cust.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "कंपनी: ${cust.companyName} | फ़ोन: ${cust.phone}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(8.dp))

                // Outstanding debt banner
                Text(
                    "आपका कुल बकाया हिसाब (Total Outstanding Due):",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹ $outstanding",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = if (outstanding > 0) CreditRed else SuccessGreen
                    )

                    Surface(
                        color = if (outstanding > 0) CreditRed.copy(alpha = 0.12f) else SuccessGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (outstanding > 0) "पेमेंट अभी बाकी है" else "हिसाब पूर्ण है",
                            color = if (outstanding > 0) CreditRed else SuccessGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // REQUESTED: 15TH MONTH DUE POPUP/BANNER REMINDER ALERT DISPLAY
        if (showPaymentReminderBanner) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2E9)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .border(2.dp, SandAccent, RoundedCornerShape(12.dp)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationImportant,
                                contentDescription = "Reminder Alert",
                                tint = DarkSaffron,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "पेमेंट सुचना (Payment Reminder Date)",
                                fontWeight = FontWeight.Bold,
                                color = DarkSaffron,
                                fontSize = 14.sp
                            )
                        }

                        // Close simulation helper
                        IconButton(onClick = { simulate15thDay = false }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = DarkSaffron)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "कृपया ध्यान दें: आज महीने की १५ तारीख आ चुकी है। कृपया श्री बालाजी स्टोर आकर दिलीप भाई के पास अपनी बकाया राशि ₹ $outstanding जमा करवाएं।",
                        fontSize = 13.sp,
                        color = Color.Black,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Demo Helper bar to toggle the 15th of the month reminder banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "Simulate",
                        tint = MainSaffron,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "१५ तारीख का नोटिफिकेशन चेक करें:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Switch(
                    checked = simulate15thDay,
                    onCheckedChange = { simulate15thDay = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = DarkSaffron)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CHRONOLOGICAL DATA DIARY LIST
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "मेरा डिजिटल खाता बही (My Ledger Logs)",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                "${ledger.size} एंट्री",
                fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.HelpOutline,
                    contentDescription = "Tip",
                    tint = CreditRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "टिप: लेनदेन में कोई गड़बड़ी शिकायत दर्ज करने के लिए, उस प्रविष्टि (Entry) को दबाकर रखें।",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 15.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (ledger.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("आपका यहाँ अभी कोई लेनदेन इतिहास नहीं है।", color = Color.Gray)
            }
        } else {
            ledger.forEach { tx ->
                LedgerRowView(
                    tx = tx,
                    isAdmin = false,
                    onLongClick = {
                        selectedDisputeTx = tx
                        disputeComment = ""
                        showDisputeModal = true
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // DISPUTE DIALOG FORM ON MOUSE LONG CLICK
        if (showDisputeModal && selectedDisputeTx != null) {
            val dispTx = selectedDisputeTx!!
            Dialog(onDismissRequest = { showDisputeModal = false }) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "शिकायत रिपोर्ट (Dispute Account Entry)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = CreditRed
                            )
                            IconButton(onClick = { showDisputeModal = false }, modifier = Modifier.size(16.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        // Original transaction description info
                        Text(
                            text = "चुनी गई प्रविष्टि:",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${dispTx.description} (₹ ${dispTx.amount}) - ${formatTimestamp(dispTx.timestamp)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Detailed comment with word-count limits (Max 100 words text constraint)
                        OutlinedTextField(
                            value = disputeComment,
                            onValueChange = { disputeComment = it },
                            label = { Text("गड़बड़ी विवरण (टिप्पणी दर्ज करें) *") },
                            placeholder = { Text("दिलीप भाई, मैंने इस दिन यह सामान नहीं लिया था...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .testTag("dispute_comment_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                        )

                        val wordCount = disputeComment.trim().split("\\s+".toRegex()).count { it.isNotEmpty() }
                        Text(
                            text = "शब्द सीमा: $wordCount/100 words",
                            fontSize = 10.sp,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            textAlign = TextAlign.End,
                            color = if (wordCount > 100) CreditRed else Color.Gray,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showDisputeModal = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("रद्द करें")
                            }

                            Button(
                                onClick = {
                                    if (disputeComment.isBlank()) {
                                        Toast.makeText(context, "विवरण खाली नहीं रख सकते!", Toast.LENGTH_SHORT).show()
                                    } else if (wordCount > 100) {
                                        Toast.makeText(context, "विवरण १०० शब्दों के भीतर होना चाहिए!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.reportDispute(
                                            transactionId = dispTx.id,
                                            customerBillNo = cust.billNumber,
                                            customerName = cust.name,
                                            commentInput = disputeComment
                                        )
                                        showDisputeModal = false
                                        Toast.makeText(context, "शिकायत दिलीप चौधरी के प्रॉब्लम बॉक्स में भेजी गई!", Toast.LENGTH_LONG).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CreditRed),
                                modifier = Modifier.weight(1.5f).testTag("dispute_submit_btn")
                            ) {
                                Text("शिकायत दर्ज करें", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
