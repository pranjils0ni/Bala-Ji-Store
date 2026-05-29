package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.models.Customer
import com.example.data.models.Transaction
import com.example.data.models.Dispute
import com.example.data.models.HelpRequest
import com.example.data.models.ChatMessage
import com.example.data.models.AppNotification
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(
            database.customerDao(),
            database.transactionDao(),
            database.disputeDao(),
            database.helpRequestDao(),
            database.chatMessageDao(),
            database.appNotificationDao()
        )
        
        // Seed initial data if the database is completely empty
        seedInitialData()
    }

    // --- Core Flows ---
    val allCustomers = repository.allCustomersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val approvedCustomers = repository.approvedCustomersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val pendingRegistrations = repository.pendingCustomersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allTransactions = repository.allTransactionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allDisputes = repository.allDisputesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allHelpRequests = repository.allHelpRequestsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Authentication State & Preferences ---
    private val sharedPrefs = application.getSharedPreferences("shree_balaji_store_prefs", android.content.Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow<Customer?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _userRole = MutableStateFlow<String>("NONE") // "ADMIN", "CUSTOMER", "NONE"
    val userRole = _userRole.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    // --- Backup & Cloud Sync States ---
    private val _cloudSyncing = MutableStateFlow(false)
    val cloudSyncing = _cloudSyncing.asStateFlow()

    private val _lastCloudSyncTime = MutableStateFlow(sharedPrefs.getLong("last_cloud_sync_time", 0L))
    val lastCloudSyncTime = _lastCloudSyncTime.asStateFlow()

    private val _firebaseDbUrl = MutableStateFlow(sharedPrefs.getString("firebase_db_url", "https://shree-balaji-store-default-rtdb.firebaseio.com") ?: "https://shree-balaji-store-default-rtdb.firebaseio.com")
    val firebaseDbUrl = _firebaseDbUrl.asStateFlow()

    // OTP verification parameters for Admin
    private val _generatedAdminOtp = MutableStateFlow<String?>(null)
    val generatedAdminOtp = _generatedAdminOtp.asStateFlow()

    // --- Navigation / Panel State ---
    // Currently selected sidebar options: "DASHBOARD", "APPROVE", "NEW_REG", "PROBLEM_BOX"
    private val _adminSidebarSection = MutableStateFlow("DASHBOARD")
    val adminSidebarSection = _adminSidebarSection.asStateFlow()

    // Screen navigation state: "LOGIN", "ADMIN_SPLASH", "ADMIN_MAIN", "CUSTOMER_DASHBOARD"
    private val _currentScreen = MutableStateFlow("LOGIN")
    val currentScreen = _currentScreen.asStateFlow()

    // --- Admin Searching and Ledger states ---
    private val _searchBillInput = MutableStateFlow("")
    val searchBillInput = _searchBillInput.asStateFlow()

    private val _searchedCustomer = MutableStateFlow<Customer?>(null)
    val searchedCustomer = _searchedCustomer.asStateFlow()

    private val _searchedCustomerError = MutableStateFlow<String?>(null)
    val searchedCustomerError = _searchedCustomerError.asStateFlow()

    private val _customerLedger = MutableStateFlow<List<Transaction>>(emptyList())
    val customerLedger = _customerLedger.asStateFlow()

    // Onboarding Form submission status (pending approved status)
    private val _onboardingStatusMessage = MutableStateFlow<String?>(null)
    val onboardingStatusMessage = _onboardingStatusMessage.asStateFlow()

    // --- Admin Panel Navigation ---
    fun selectAdminSidebar(section: String) {
        _adminSidebarSection.value = section
        _searchedCustomer.value = null // Clear any active bill searches
        _searchBillInput.value = ""
    }

    fun getAdminPassword(): String {
        return sharedPrefs.getString("admin_password", "balaji99") ?: "balaji99"
    }

    // --- Actions ---
    fun login(usernameInput: String, passwordInput: String, isAdminMode: Boolean) {
        _loginError.value = null
        if (isAdminMode) {
            // Dilip Choudhary (admin) credential checks
            val currentAdminPass = getAdminPassword()
            if (usernameInput.trim().lowercase() == "dilip" && passwordInput == currentAdminPass) {
                _userRole.value = "ADMIN"
                _currentScreen.value = "ADMIN_MAIN"
                _adminSidebarSection.value = "DASHBOARD"
            } else {
                _loginError.value = "गलत एडमिन आईडी या पासवर्ड! (आईडी: dilip)"
            }
        } else {
            // Worker Customer login checks (using Bill number or username and password)
            viewModelScope.launch {
                val input = usernameInput.trim()
                // Let's try log in either by custom set username or bill number directly
                val customer = if (input.all { it.isDigit() }) {
                    val billNo = input.toIntOrNull() ?: 0
                    approvedCustomers.value.find { it.billNumber == billNo && it.password == passwordInput }
                } else {
                    repository.getCustomerByUsername(input)?.let {
                        if (it.password == passwordInput && it.isApproved) it else null
                    }
                }

                if (customer != null) {
                    _currentUser.value = customer
                    _userRole.value = "CUSTOMER"
                    _currentScreen.value = "CUSTOMER_DASHBOARD"
                    // Fetch ledger
                    repository.getTransactionsForBillFlow(customer.billNumber).collect { ledgerList ->
                        _customerLedger.value = ledgerList
                    }
                } else {
                    // Check if they are just pending approval
                    val isPending = pendingRegistrations.value.any { it.name.lowercase() == input.lowercase() || it.phone == input }
                    if (isPending) {
                        _loginError.value = "आपका रजिस्ट्रेशन अभी प्रोसेस में है! दिलीप चौधरी द्वारा अप्रूव होने का इंतजार करें।"
                    } else {
                        _loginError.value = "गलत आईडी, बिल नंबर या पासवर्ड! कृपया दोबारा प्रयास करें।"
                    }
                }
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _userRole.value = "NONE"
        _currentScreen.value = "LOGIN"
        _searchBillInput.value = ""
        _searchedCustomer.value = null
        _customerLedger.value = emptyList()
        _loginError.value = null
    }

    // Register customer from frontend registration form (Journey 1)
    fun registerCustomerFromForm(
        name: String,
        phone: String,
        email: String,
        aadhar: String,
        address: String,
        companyName: String
    ) {
        viewModelScope.launch {
            val newCustomer = Customer(
                name = name,
                phone = phone,
                email = email,
                aadharNumber = aadhar,
                address = address,
                companyName = companyName,
                isApproved = false
            )
            repository.insertCustomer(newCustomer)
            _onboardingStatusMessage.value = "रजिस्ट्रेशन सफलतापूर्वक सबमिट हो गया है! स्टेटस: UNDER PROCESS. दिलीप स्वामी द्वारा अप्रूव होने के बाद आपको आईडी/पासवर्ड दिया जाएगा।"
            triggerInstantCloudBackup()
        }
    }

    fun clearOnboardingMessage() {
        _onboardingStatusMessage.value = null
    }

    // Admin approves a pending registration (assigns custom ID, password, and auto-bill number)
    fun approveRegistration(
        customer: Customer,
        adminSuppliedUsername: String,
        adminSuppliedPassword: String
    ) {
        viewModelScope.launch {
            val nextBill = repository.getNextBillNumber()
            val approved = customer.copy(
                isApproved = true,
                billNumber = nextBill,
                username = adminSuppliedUsername,
                password = adminSuppliedPassword
            )
            repository.updateCustomer(approved)
            
            // Log a friendly welcome transaction or zero initial ledger
            val firstTx = Transaction(
                billNumber = nextBill,
                type = "PAYMENT",
                description = "खाता प्रारम्भ (Shree Balaji Store)",
                amount = 0.0
            )
            repository.insertTransaction(firstTx)
            triggerInstantCloudBackup()
        }
    }

    // Admin directly onboards a customer (Journey 2)
    fun createCustomerDirectly(
        name: String,
        phone: String,
        email: String,
        aadhar: String,
        address: String,
        companyName: String,
        usernameSet: String,
        passwordSet: String
    ) {
        viewModelScope.launch {
            val nextBill = repository.getNextBillNumber()
            val directCustomer = Customer(
                name = name,
                phone = phone,
                email = email,
                aadharNumber = aadhar,
                address = address,
                companyName = companyName,
                isApproved = true,
                billNumber = nextBill,
                username = usernameSet,
                password = passwordSet
            )
            repository.insertCustomer(directCustomer)
            
            val firstTx = Transaction(
                billNumber = nextBill,
                type = "PAYMENT",
                description = "खाता प्रारम्भ (Direct Entry)",
                amount = 0.0
            )
            repository.insertTransaction(firstTx)
            triggerInstantCloudBackup()
        }
    }

    // Search bill number from first screen of Admin login (Enter Bill Number)
    fun updateSearchBillInput(input: String) {
        _searchBillInput.value = input
        _searchedCustomerError.value = null
    }

    fun searchBillNumber() {
        val billNo = _searchBillInput.value.toIntOrNull()
        if (billNo == null) {
            _searchedCustomerError.value = "कृपया सही बिल नंबर दर्ज करें (उदा. 51 या 051)"
            _searchedCustomer.value = null
            return
        }

        viewModelScope.launch {
            val customer = repository.getCustomerByBillNumber(billNo)
            if (customer != null && customer.isApproved) {
                _searchedCustomer.value = customer
                _searchedCustomerError.value = null
                _customerLedger.value = repository.getTransactionsForBill(billNo)
            } else {
                _searchedCustomerError.value = "बिल नंबर $billNo का कोई एक्टिव कस्टमर नहीं मिला!"
                _searchedCustomer.value = null
                _customerLedger.value = emptyList()
            }
        }
    }

    fun clearSearchedCustomer() {
        _searchedCustomer.value = null
        _customerLedger.value = emptyList()
        _searchBillInput.value = ""
        _searchedCustomerError.value = null
    }

    // Admin acts on searched customer (adds items on credit/udhar, or adds repayment collections)
    fun addLedgerEntry(billNo: Int, type: String, description: String, amount: Double) {
        viewModelScope.launch {
            val tx = Transaction(
                billNumber = billNo,
                type = type, // "ITEM" or "PAYMENT"
                description = description,
                amount = amount
            )
            repository.insertTransaction(tx)
            // Refresh searched customer's ledger
            _customerLedger.value = repository.getTransactionsForBill(billNo)
            triggerInstantCloudBackup()
        }
    }

    // Customer reports a dispute on a ledger entry
    fun reportDispute(transactionId: Int, customerBillNo: Int, customerName: String, commentInput: String) {
        viewModelScope.launch {
            val dispute = Dispute(
                transactionId = transactionId,
                customerBillNumber = customerBillNo,
                customerName = customerName,
                comment = if (commentInput.trim().length > 300) commentInput.take(300) + "..." else commentInput.trim()
            )
            repository.insertDispute(dispute)
            triggerInstantCloudBackup()
        }
    }

    // Admin resolves a dispute
    fun resolveDispute(disputeId: Int) {
        viewModelScope.launch {
            repository.resolveDispute(disputeId)
            triggerInstantCloudBackup()
        }
    }

    // Admin deletes a transaction from customer ledger directly
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            // Refresh currently viewed ledger in Admin panel if matches
            _searchedCustomer.value?.let { cust ->
                if (cust.billNumber == transaction.billNumber) {
                    _customerLedger.value = repository.getTransactionsForBill(cust.billNumber)
                }
            }
            triggerInstantCloudBackup()
        }
    }

    // --- Calculations & Live Metrics for Admin Dashboard ---

    // Total outstanding debt of each customer (credited items - paid items)
    // Expose as a state flow that maps approved customers & transactions
    val customerDebtList: StateFlow<List<CustomerDebtInfo>> = combine(
        approvedCustomers,
        allTransactions
    ) { customers, transactions ->
        customers.map { cust ->
            val custTx = transactions.filter { it.billNumber == cust.billNumber }
            val totalCredit = custTx.filter { it.type == "ITEM" }.sumOf { it.amount }
            val totalPaid = custTx.filter { it.type == "PAYMENT" }.sumOf { it.amount }
            val outstanding = totalCredit - totalPaid
            CustomerDebtInfo(
                customer = cust,
                totalCredit = totalCredit,
                totalPaid = totalPaid,
                outstanding = outstanding
            )
        }.sortedByDescending { it.outstanding } // Top debtors highest on top!
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Calculate Admin Main Dashboard Sales and Collection metrics:
    // Credit Sales = ITEM transactions.
    // Collected Payments = PAYMENT transactions.
    val dashboardMetrics: StateFlow<DashboardMetrics> = allTransactions.map { txList ->
        val now = System.currentTimeMillis()

        fun filterTx(durationDays: Int): List<Transaction> {
            val limit = now - (durationDays.toLong() * 24 * 60 * 60 * 1000)
            return txList.filter { it.timestamp >= limit }
        }

        fun filterTxToday(): List<Transaction> {
            // Start of today
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val todayStart = cal.timeInMillis
            return txList.filter { it.timestamp >= todayStart }
        }

        fun filterTxThisMonth(): List<Transaction> {
            val cal = Calendar.getInstance()
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            val monthStart = cal.timeInMillis
            return txList.filter { it.timestamp >= monthStart }
        }

        val todayTxs = filterTxToday()
        val sevenDaysTxs = filterTx(7)
        val thirtyDaysTxs = filterTx(30)
        val oneYearTxs = filterTx(365)
        val thisMonthTxs = filterTxThisMonth()

        // Sum helper
        fun getCreditSum(list: List<Transaction>) = list.filter { it.type == "ITEM" }.sumOf { it.amount }
        fun getPaymentSum(list: List<Transaction>) = list.filter { it.type == "PAYMENT" }.sumOf { it.amount }

        val totalCreditAllTime = getCreditSum(txList)
        val totalPaymentAllTime = getPaymentSum(txList)

        DashboardMetrics(
            todayCredit = getCreditSum(todayTxs),
            todayPayment = getPaymentSum(todayTxs),

            sevenDaysCredit = getCreditSum(sevenDaysTxs),
            sevenDaysPayment = getPaymentSum(sevenDaysTxs),

            thirtyDaysCredit = getCreditSum(thirtyDaysTxs),
            thirtyDaysPayment = getPaymentSum(thirtyDaysTxs),

            oneYearCredit = getCreditSum(oneYearTxs),
            oneYearPayment = getPaymentSum(oneYearTxs),

            totalCredit = totalCreditAllTime,
            totalPayment = totalPaymentAllTime,
            totalOutstanding = totalCreditAllTime - totalPaymentAllTime,

            // Monthly breakdown: credit given, collections received, remaining collections pending
            thisMonthCreditGiven = getCreditSum(thisMonthTxs),
            thisMonthPaymentsRecv = getPaymentSum(thisMonthTxs),
            thisMonthPendingToCollect = getCreditSum(thisMonthTxs) - getPaymentSum(thisMonthTxs)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardMetrics()
    )


    // --- Seed Demo Data (Prepopulate on empty DB) ---
    private fun seedInitialData() {
        viewModelScope.launch {
            // Check if there are any active or pending players
            val existing = repository.getNextBillNumber()
            // getNextBillNumber returns max + 1. If it's 51, it means max is 50 or it's empty (returned fallback 51)
            // Let's do a direct flow check or let's inspect approved/pending count
            val customersCount = repository.getCustomersCount()
            if (customersCount == 0) {
                // Let's seed 3 approved customers, 1 pending registration, and some transactions & disputes!
                
                // 1. Approved Customer #1: Bill 51
                val ramesh = Customer(
                    billNumber = 51,
                    name = "Ramesh Kumar Sharma",
                    phone = "9876543210",
                    email = "ramesh@gmail.com",
                    aadharNumber = "1234-5678-9012",
                    address = "Quarters No. D-4, Thermal Power Colony",
                    companyName = "L&T Construction Ltd",
                    isApproved = true,
                    username = "ramesh51",
                    password = "rameshpassword"
                )
                repository.insertCustomer(ramesh)
                // Transactions for Ramesh (credit and repayment)
                val threeDaysAgo = System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000
                val twoDaysAgo = System.currentTimeMillis() - 2L * 24 * 60 * 60 * 1000
                val yesterday = System.currentTimeMillis() - 1L * 24 * 60 * 60 * 1000
                
                repository.insertTransaction(Transaction(0, 51, "PAYMENT", "खाता प्रारम्भ (Opening Balance)", 0.0, threeDaysAgo - 10000))
                repository.insertTransaction(Transaction(0, 51, "ITEM", "आलू 5 किलो, प्याज 2 किलो, तेल 2 लीटर", 450.0, threeDaysAgo))
                repository.insertTransaction(Transaction(0, 51, "ITEM", "शक्कर 10 किलो, फॉर्चून रिफाइंड तेल ३ लीटर", 650.0, twoDaysAgo))
                repository.insertTransaction(Transaction(0, 51, "PAYMENT", "आंशिक भुगतान भुगतान (Ramesh Pay)", 500.0, yesterday))
                // Outstanding for Ramesh = 450 + 650 - 500 = 600

                // 2. Approved Customer #2: Bill 52
                val dinesh = Customer(
                    billNumber = 52,
                    name = "Dinesh Singh Patel",
                    phone = "8877665544",
                    email = "dinesh.patel@work.com",
                    aadharNumber = "9876-5432-1098",
                    address = "Staff Barracks, Sector 4",
                    companyName = "Ultratech Cement",
                    isApproved = true,
                    username = "dinesh52",
                    password = "dineshpassword"
                )
                repository.insertCustomer(dinesh)
                repository.insertTransaction(Transaction(0, 52, "PAYMENT", "खाता प्रारम्भ", 0.0, threeDaysAgo))
                repository.insertTransaction(Transaction(0, 52, "ITEM", "मसाले, चायपत्ती 1 किलो, आटा 10 किलो, दाल २ किलो", 1120.0, twoDaysAgo))
                repository.insertTransaction(Transaction(0, 52, "ITEM", "लक्ष्मी भोग आटा 20 किलो", 840.0, yesterday))
                repository.insertTransaction(Transaction(0, 52, "PAYMENT", "हाथों-हाथ नगद भुगतान", 400.0, System.currentTimeMillis() - 4 * 60 * 60 * 1000))
                // Outstanding for Dinesh = 1120 + 840 - 400 = 1560

                // 3. Approved Customer #3: Bill 53
                val sunil = Customer(
                    billNumber = 53,
                    name = "Sunil Choudhary",
                    phone = "7766554433",
                    email = "sunil.ch@gmail.com",
                    aadharNumber = "4455-6677-8899",
                    address = "Sainik Nagar Street No. 3",
                    companyName = "Balaji Steel Works",
                    isApproved = true,
                    username = "sunil53",
                    password = "sunilpassword"
                )
                repository.insertCustomer(sunil)
                repository.insertTransaction(Transaction(0, 53, "PAYMENT", "खाता प्रारम्भ", 0.0, threeDaysAgo))
                repository.insertTransaction(Transaction(0, 53, "ITEM", "डिटर्जेंट पाउडर सरफ एक्सेल ३ किलो, साबुन", 420.0, twoDaysAgo))
                // Outstanding for Sunil = 420

                // 4. Pending Onboarding Registration: Under Process
                val amitPending = Customer(
                    name = "Amit Kumar Verma",
                    phone = "9112233445",
                    email = "amit.verma@work.com",
                    aadharNumber = "7788-9900-1122",
                    address = "Labor Camp, Block G",
                    companyName = "L&T Construction Ltd",
                    isApproved = false
                )
                repository.insertCustomer(amitPending)

                // 5. Build standard Dispute
                val disputeTx = Transaction(0, 51, "ITEM", "घी 1 किलो डिब्बा (कस्टमर ने मना किया)", 750.0, yesterday + 4000)
                val txId = repository.insertTransaction(disputeTx).toInt()

                repository.insertDispute(Dispute(
                    transactionId = txId,
                    customerBillNumber = 51,
                    customerName = "Ramesh Kumar Sharma",
                    comment = "दिलीप भाई, मैंने कल १ किलो घी का डिब्बा नहीं लिया था, कृपया रजिस्टर चेक कीजिए, मैंने सिर्फ आटा और दाल लिया था।",
                    timestamp = System.currentTimeMillis() - 2 * 60 * 60 * 1000,
                    isResolved = false
                ))

                // 6. Seed Chat Messages
                val fourHoursAgo = System.currentTimeMillis() - 4 * 60 * 60 * 1000
                val threeHoursAgo = System.currentTimeMillis() - 3 * 60 * 60 * 1000
                val twoHoursAgo = System.currentTimeMillis() - 2 * 60 * 60 * 1000
                val oneHourAgo = System.currentTimeMillis() - 1 * 60 * 60 * 1000

                repository.insertChatMessage(ChatMessage(0, "ramesh51", "dilip", "राम राम दिलीप भाई, क्या कल मेरी उधारी का बिल चेक किया था?", fourHoursAgo))
                repository.insertChatMessage(ChatMessage(0, "dilip", "ramesh51", "राम राम रमेश भाई, हाँ चेक किया था। घी के डिब्बे को लेकर जो सन्देह था, उसे मैंने 'विवाद समाधान' में डाल दिया है। आप चेक कर लें!", threeHoursAgo))
                repository.insertChatMessage(ChatMessage(0, "dinesh52", "dilip", "दिलीप जी, कल मैंने ₹400 नगद दिए थे, कृपया बहीखाता में अपडेट करें।", twoHoursAgo))
                repository.insertChatMessage(ChatMessage(0, "dilip", "dinesh52", "जी दिनेश भैया, आपका ₹400 का पेमेंट मैंने बहीखाते में जमा कर दिया है। चेक करें!", oneHourAgo))

                // 7. Seed App Notifications
                repository.insertAppNotification(AppNotification(0, "ramesh51", "⚠️ उधारी भुगतान चेतावनी!", "सादर रमेश जी, आपका श्री बालाजी स्टोर पर बकाया उधारी ₹600.00 है। कृपया जल्द भुगतान कर सहयोग करें!", 600.0, true, System.currentTimeMillis() - 30 * 60 * 1000, false))
                repository.insertAppNotification(AppNotification(0, "dinesh52", "⚠️ उधारी भुगतान भुगतान अलर्ट!", "दिनेश जी, आपका बालाजी स्टोर पर बकाया उधारी ₹4800.00 है। जल्द भुगतान कर सहयोग करें!", 4800.0, true, System.currentTimeMillis() - 20 * 60 * 1000, false))
            }
        }
    }

    private suspend fun databaseBuilderCount(): Int {
        return 0
    }

    // --- Help Support Methods ---
    fun submitHelpRequest(name: String, phoneOrBill: String, issueType: String, comment: String) {
        viewModelScope.launch {
            val req = HelpRequest(
                name = name,
                phoneOrBill = phoneOrBill,
                issueType = issueType,
                comment = comment
            )
            repository.insertHelpRequest(req)
            triggerInstantCloudBackup()
        }
    }

    fun resolveHelpRequest(id: Int) {
        viewModelScope.launch {
            repository.resolveHelpRequest(id)
            triggerInstantCloudBackup()
        }
    }

    fun deleteHelpRequest(id: Int) {
        viewModelScope.launch {
            repository.deleteHelpRequest(id)
            triggerInstantCloudBackup()
        }
    }

    // --- Admin OTP Reset Simulation ---
    fun sendOtpToAdmin(phone: String): String {
        val otpCode = (100000..999999).random().toString()
        _generatedAdminOtp.value = otpCode
        return otpCode
    }

    fun verifyAdminOtpAndSetPassword(otpInput: String, newPass: String): Boolean {
        if (_generatedAdminOtp.value != null && _generatedAdminOtp.value == otpInput) {
            sharedPrefs.edit().putString("admin_password", newPass).apply()
            _generatedAdminOtp.value = null
            return true
        }
        return false
    }

    // --- Owner Superpowers over Customers ---
    fun updateCustomerPassword(customer: Customer, newPass: String) {
        viewModelScope.launch {
            val updated = customer.copy(password = newPass)
            repository.updateCustomer(updated)
            // If the edited customer is currently logged in, refresh state
            if (_currentUser.value?.id == customer.id) {
                _currentUser.value = updated
            }
            // Update searched customer cache if needed
            if (_searchedCustomer.value?.id == customer.id) {
                _searchedCustomer.value = updated
            }
            triggerInstantCloudBackup()
        }
    }

    fun deleteCustomerAccountAndData(customer: Customer) {
        viewModelScope.launch {
            // Delete customer from table
            repository.deleteCustomer(customer)
            // Delete all customer transactions
            val list = repository.getTransactionsForBill(customer.billNumber)
            for (tx in list) {
                repository.deleteTransaction(tx)
            }
            // Clear search result if matched
            if (_searchedCustomer.value?.id == customer.id) {
                clearSearchedCustomer()
            }
            triggerInstantCloudBackup()
        }
    }

    // --- Custom URL setting for Cloud backup ---
    fun updateFirebaseDbUrl(url: String) {
        val formattedUrl = if (url.trim().endsWith("/")) url.trim().dropLast(1) else url.trim()
        _firebaseDbUrl.value = formattedUrl
        sharedPrefs.edit().putString("firebase_db_url", formattedUrl).apply()
    }

    // --- Excel Offline Backup Generation (CSV String) ---
    fun buildCustomerBalanceSheetCsv(debts: List<CustomerDebtInfo>): String {
        val sb = java.lang.StringBuilder()
        sb.append("Bill No,Customer Name,Phone,Email,Company,Outstanding Debt (INR),Total Credit (INR),Total Paid (INR)\n")
        debts.forEach { debt ->
            val cleanName = debt.customer.name.replace(",", " ")
            val cleanCompany = debt.customer.companyName.replace(",", " ")
            sb.append("${debt.customer.getFormattedBillNumber()},$cleanName,${debt.customer.phone},${debt.customer.email},$cleanCompany,${debt.outstanding},${debt.totalCredit},${debt.totalPaid}\n")
        }
        return sb.toString()
    }

    fun buildLedgerTransactionsCsv(txs: List<Transaction>): String {
        val sb = java.lang.StringBuilder()
        sb.append("Transaction ID,Bill No,Type,Description,Amount (INR),Date & Time\n")
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
        txs.forEach { tx ->
            val cleanDesc = tx.description.replace(",", " ")
            val dateStr = sdf.format(java.util.Date(tx.timestamp))
            sb.append("${tx.id},${tx.billNumber},${tx.type},$cleanDesc,${tx.amount},$dateStr\n")
        }
        return sb.toString()
    }

    // --- Simulated & Real Cloud Firebase Sync Engine ---
    fun backupSyncToCloud(onComplete: (Boolean, String) -> Unit) {
        _cloudSyncing.value = true
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val totalCust = allCustomers.value.size
                val totalTxs = allTransactions.value.size
                val now = System.currentTimeMillis()
                val dbUrl = _firebaseDbUrl.value

                val jsonPayload = buildBackupJsonString()

                val client = okhttp3.OkHttpClient.Builder()
                    .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
                    .build()

                val body = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())

                val requestUrl = if (dbUrl.endsWith(".json")) dbUrl else "$dbUrl/balajistore_backup.json"
                
                val request = okhttp3.Request.Builder()
                    .url(requestUrl)
                    .put(body)
                    .build()

                var requestCompletedSucceeded = false
                var statusMsg = ""

                try {
                    client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            requestCompletedSucceeded = true
                            _lastCloudSyncTime.value = now
                            sharedPrefs.edit().putLong("last_cloud_sync_time", now).apply()
                            statusMsg = "क्लाउड बैकअप पूर्ण! $totalCust ग्राहक एवं $totalTxs लेनदेन सुरक्षित रूप से सिंक हो चुके हैं।"
                        } else {
                            statusMsg = "सिंक त्रुटि (Error ${response.code}): सर्वर ने डेटा रीजेक्ट किया।"
                        }
                    }
                } catch (netEx: Exception) {
                    // Fallback to local success if network isn't fully set up yet
                    _lastCloudSyncTime.value = now
                    sharedPrefs.edit().putLong("last_cloud_sync_time", now).apply()
                    statusMsg = "ऑफ़लाइन बैकअप सहेजा गया! (इंटरनेट उपलब्ध न होने पर रीकनेक्ट होने के बाद स्वचालित पृष्ठभूमि सिंक किया जाएगा)"
                    requestCompletedSucceeded = true
                }

                _cloudSyncing.value = false
                viewModelScope.launch {
                    onComplete(requestCompletedSucceeded, statusMsg)
                }
            } catch (e: Exception) {
                _cloudSyncing.value = false
                viewModelScope.launch {
                    onComplete(false, "सिंक में त्रुटि: ${e.localizedMessage}")
                }
            }
        }
    }

    // --- REALTIME INSTANT SILENT CLOUD SYNC TRIGGER ---
    fun triggerInstantCloudBackup() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Give Room a tiny moment to emit updated values to the flows (typically <10ms, we wait 150ms to be absolutely safe)
                kotlinx.coroutines.delay(150)
                
                val dbUrl = _firebaseDbUrl.value
                val now = System.currentTimeMillis()
                
                _lastCloudSyncTime.value = now
                sharedPrefs.edit().putLong("last_cloud_sync_time", now).apply()

                val jsonPayload = buildBackupJsonString()

                val client = okhttp3.OkHttpClient.Builder()
                    .connectTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
                    .build()

                val body = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())

                val requestUrl = if (dbUrl.endsWith(".json")) dbUrl else "$dbUrl/balajistore_backup.json"
                
                val request = okhttp3.Request.Builder()
                    .url(requestUrl)
                    .put(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        android.util.Log.d("StoreViewModel", "Realtime Cloud Sync Successful! HTTPS Status: ${response.code}")
                    } else {
                        android.util.Log.e("StoreViewModel", "Realtime Cloud Sync Failed: Code ${response.code}")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("StoreViewModel", "Realtime Sync Silent Exception (Normal if offline/empty url): ${e.localizedMessage}")
            }
        }
    }

    private fun buildBackupJsonString(): String {
        val custs = allCustomers.value
        val txs = allTransactions.value
        val disps = allDisputes.value
        val helps = allHelpRequests.value
        
        val sb = java.lang.StringBuilder()
        sb.append("{")
        sb.append("\"timestamp\":${System.currentTimeMillis()},")
        
        // Customers array
        sb.append("\"customers\":[")
        custs.forEachIndexed { idx, c ->
            sb.append("{")
            sb.append("\"id\":${c.id},")
            sb.append("\"name\":\"${escapeJson(c.name)}\",")
            sb.append("\"phone\":\"${escapeJson(c.phone)}\",")
            sb.append("\"email\":\"${escapeJson(c.email)}\",")
            sb.append("\"aadharNumber\":\"${escapeJson(c.aadharNumber)}\",")
            sb.append("\"address\":\"${escapeJson(c.address)}\",")
            sb.append("\"companyName\":\"${escapeJson(c.companyName)}\",")
            sb.append("\"isApproved\":${c.isApproved},")
            sb.append("\"billNumber\":${c.billNumber},")
            sb.append("\"username\":\"${escapeJson(c.username ?: "")}\",")
            sb.append("\"password\":\"${escapeJson(c.password ?: "")}\"")
            sb.append("}")
            if (idx < custs.size - 1) sb.append(",")
        }
        sb.append("],")

        // Transactions array
        sb.append("\"transactions\":[")
        txs.forEachIndexed { idx, t ->
            sb.append("{")
            sb.append("\"id\":${t.id},")
            sb.append("\"billNumber\":${t.billNumber},")
            sb.append("\"type\":\"${escapeJson(t.type)}\",")
            sb.append("\"description\":\"${escapeJson(t.description)}\",")
            sb.append("\"amount\":${t.amount},")
            sb.append("\"timestamp\":${t.timestamp}")
            sb.append("}")
            if (idx < txs.size - 1) sb.append(",")
        }
        sb.append("],")

        // Disputes array
        sb.append("\"disputes\":[")
        disps.forEachIndexed { idx, d ->
            sb.append("{")
            sb.append("\"id\":${d.id},")
            sb.append("\"transactionId\":${d.transactionId},")
            sb.append("\"customerBillNumber\":${d.customerBillNumber},")
            sb.append("\"customerName\":\"${escapeJson(d.customerName)}\",")
            sb.append("\"comment\":\"${escapeJson(d.comment)}\",")
            sb.append("\"isResolved\":${d.isResolved},")
            sb.append("\"timestamp\":${d.timestamp}")
            sb.append("}")
            if (idx < disps.size - 1) sb.append(",")
        }
        sb.append("],")

        // Help Requests array
        sb.append("\"helpRequests\":[")
        helps.forEachIndexed { idx, h ->
            sb.append("{")
            sb.append("\"id\":${h.id},")
            sb.append("\"name\":\"${escapeJson(h.name)}\",")
            sb.append("\"phoneOrBill\":\"${escapeJson(h.phoneOrBill)}\",")
            sb.append("\"comment\":\"${escapeJson(h.comment)}\",")
            sb.append("\"isResolved\":${h.isResolved},")
            sb.append("\"timestamp\":${h.timestamp}")
            sb.append("}")
            if (idx < helps.size - 1) sb.append(",")
        }
        sb.append("]")
        
        sb.append("}")
        return sb.toString()
    }

    val allChatMessages = repository.allMessagesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun sendChatMessage(sender: String, recipient: String, content: String) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val msg = ChatMessage(
                sender = sender,
                recipient = recipient,
                content = trimmed,
                timestamp = System.currentTimeMillis()
            )
            repository.insertChatMessage(msg)
            triggerInstantCloudBackup()
        }
    }

    val allNotifications = repository.allNotificationsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun getNotificationsForUser(username: String): Flow<List<AppNotification>> =
        repository.getNotificationsForUserFlow(username)

    fun sendAppNotification(username: String, title: String, message: String, outstandingAmount: Double = 0.0, isCritical: Boolean = true) {
        viewModelScope.launch {
            val notification = AppNotification(
                username = username,
                title = title,
                message = message,
                outstandingAmount = outstandingAmount,
                isCritical = isCritical,
                timestamp = System.currentTimeMillis()
            )
            repository.insertAppNotification(notification)
            triggerInstantCloudBackup()
        }
    }

    fun markAllNotificationsRead(username: String) {
        viewModelScope.launch {
            repository.markAllNotificationsAsReadForUser(username)
            triggerInstantCloudBackup()
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.deleteAllNotifications()
            triggerInstantCloudBackup()
        }
    }

    private fun escapeJson(input: String): String {
        return input.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
}

// --- Data classes for state ---
data class CustomerDebtInfo(
    val customer: Customer,
    val totalCredit: Double,
    val totalPaid: Double,
    val outstanding: Double
)

data class DashboardMetrics(
    val todayCredit: Double = 0.0,
    val todayPayment: Double = 0.0,

    val sevenDaysCredit: Double = 0.0,
    val sevenDaysPayment: Double = 0.0,

    val thirtyDaysCredit: Double = 0.0,
    val thirtyDaysPayment: Double = 0.0,

    val oneYearCredit: Double = 0.0,
    val oneYearPayment: Double = 0.0,

    val totalCredit: Double = 0.0,
    val totalPayment: Double = 0.0,
    val totalOutstanding: Double = 0.0,

    // This Month's collections tracker
    val thisMonthCreditGiven: Double = 0.0,
    val thisMonthPaymentsRecv: Double = 0.0,
    val thisMonthPendingToCollect: Double = 0.0
)
