package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.models.Customer
import com.example.data.models.Transaction
import com.example.data.models.Dispute
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(
            database.customerDao(),
            database.transactionDao(),
            database.disputeDao()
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

    // --- Authentication State ---
    private val _currentUser = MutableStateFlow<Customer?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _userRole = MutableStateFlow<String>("NONE") // "ADMIN", "CUSTOMER", "NONE"
    val userRole = _userRole.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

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

    // --- Actions ---
    fun login(usernameInput: String, passwordInput: String, isAdminMode: Boolean) {
        _loginError.value = null
        if (isAdminMode) {
            // Dilip Choudhary (admin) credential checks
            if (usernameInput.trim().lowercase() == "dilip" && passwordInput == "balaji99") {
                _userRole.value = "ADMIN"
                _currentScreen.value = "ADMIN_MAIN"
                _adminSidebarSection.value = "DASHBOARD"
            } else {
                _loginError.value = "गलत एडमिन आईडी या पासवर्ड! (आईडी: dilip, पासवर्ड: balaji99)"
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
        }
    }

    // Admin resolves a dispute
    fun resolveDispute(disputeId: Int) {
        viewModelScope.launch {
            repository.resolveDispute(disputeId)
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
            val customersCount = databaseBuilderCount()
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
            }
        }
    }

    private suspend fun databaseBuilderCount(): Int {
        // Direct flow count or get size
        return AppDatabase.getDatabase(getApplication()).customerDao().getApprovedCustomersFlow().first().size +
               AppDatabase.getDatabase(getApplication()).customerDao().getPendingCustomersFlow().first().size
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
