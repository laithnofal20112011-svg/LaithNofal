package com.example.ui

import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.utils.Locales
import com.example.utils.PdfInvoiceGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class CartItem(
    val product: Product,
    var quantity: Int
)

class PosViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = PosRepository(
        database.productDao(),
        database.invoiceDao(),
        database.userDao(),
        database.customerDao()
    )

    // Language setting ("ar" / "en")
    val language = MutableStateFlow("en")

    // UI state streams
    val allProducts = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInvoices = repository.allInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomers = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart items (observable in Compose)
    val cartItems = mutableStateListOf<CartItem>()

    // Filters
    val selectedCategoryEn = MutableStateFlow("All")
    val searchQuery = MutableStateFlow("")

    // Checkout/Billing states
    val paymentMethod = MutableStateFlow("Cash") // "Cash", "Stripe", "PayPal", "Fawry"
    val cashPaidAmount = MutableStateFlow("")
    val customerName = MutableStateFlow("")

    // Selected customer for loyalty/discount
    val selectedCustomer = MutableStateFlow<Customer?>(null)

    // Printer connection states
    val printerStatus = MutableStateFlow("Disconnected") // "Disconnected", "Scanning", "Connected"
    val connectedPrinterName = MutableStateFlow<String?>(null)
    val printerLogs = MutableStateFlow<List<String>>(emptyList())

    // Last generated invoice
    val lastGeneratedInvoice = MutableStateFlow<Invoice?>(null)
    val latestPdfFile = MutableStateFlow<File?>(null)

    // Multi-user Security authentication states
    val currentUser = MutableStateFlow<User?>(null)
    val typingPin = MutableStateFlow("")
    val loginError = MutableStateFlow<String?>(null)

    // Online Payments integration simulation states
    val cardNo = MutableStateFlow("")
    val cardExpiry = MutableStateFlow("")
    val cardCvc = MutableStateFlow("")
    val payPalEmail = MutableStateFlow("")
    val fawryReferenceNumber = MutableStateFlow<String?>(null)
    val isGatewayProcessing = MutableStateFlow(false)
    val gatewayTxId = MutableStateFlow<String?>(null)

    init {
        // Pre-populate demo resources & default roles
        viewModelScope.launch {
            // Setup demo products if empty
            database.productDao().getAllProducts().first().let { currentList ->
                if (currentList.isEmpty()) {
                    loadDemoProducts()
                }
            }
            // Setup default role users if empty
            database.userDao().getAllUsers().first().let { userList ->
                if (userList.isEmpty()) {
                    loadDefaultUsers()
                }
            }
            // Setup trial Customers if empty
            database.customerDao().getAllCustomers().first().let { customerList ->
                if (customerList.isEmpty()) {
                    loadDemoCustomers()
                }
            }
        }
    }

    private suspend fun loadDefaultUsers() {
        val admin = User(username = "Admin User", pinCode = "1111", role = "Admin", permissions = "ALL,MANAGE_USERS,VIEW_REPORTS,MANAGE_STOCK,SELL")
        val accountant = User(username = "Accountant", pinCode = "2222", role = "Accountant", permissions = "VIEW_REPORTS,EXPORT_PDF")
        val salesperson = User(username = "Salesperson", pinCode = "3333", role = "Salesperson", permissions = "SELL")
        repository.insertUser(admin)
        repository.insertUser(accountant)
        repository.insertUser(salesperson)
        addLog("Security model instantiated with Admin(1111), Accountant(2222), Salesperson(3333).")
    }

    private suspend fun loadDemoCustomers() {
        val customer1 = Customer(name = "Fatima Al-Mansoor", phone = "0532156789", email = "fatima@example.com", notes = "VIP Customer - loves Matcha Coffee", points = 125, purchaseCount = 12, totalSpent = 350.50)
        val customer2 = Customer(name = "Ahmed Al-Harbi", phone = "0559988776", email = "ahmed.harbi@example.com", notes = "Frequent Retail shopper", points = 45, purchaseCount = 4, totalSpent = 112.00)
        val customer3 = Customer(name = "Johnathan Doe", phone = "0501122334", email = "john@example.com", notes = "Regular tea enthusiast", points = 10, purchaseCount = 1, totalSpent = 22.00)
        
        repository.insertCustomer(customer1)
        repository.insertCustomer(customer2)
        repository.insertCustomer(customer3)
        addLog("CRM Engine synced. Loaded 3 active VIP/customer profiles.")
    }

    private suspend fun loadDemoProducts() {
        val demoItems = listOf(
            Product(nameAr = "كابتشينو كلاسيك", nameEn = "Classic Cappuccino", price = 15.0, cost = 5.0, stock = 45, categoryAr = "القهوة والمشروبات", categoryEn = "Coffee & Drinks", barcode = "628001"),
            Product(nameAr = "لاتيه بارد مخملي", nameEn = "Cold Velvet Latte", price = 18.0, cost = 6.0, stock = 35, categoryAr = "القهوة والمشروبات", categoryEn = "Coffee & Drinks", barcode = "628002"),
            Product(nameAr = "قهوة اليوم السوداء", nameEn = "Black Coffee of the Day", price = 10.0, cost = 2.5, stock = 120, categoryAr = "القهوة والمشروبات", categoryEn = "Coffee & Drinks", barcode = "628003"),
            Product(nameAr = "ماتشا لاتيه كريمي", nameEn = "Creamy Matcha Latte", price = 22.0, cost = 8.0, stock = 25, categoryAr = "القهوة والمشروبات", categoryEn = "Coffee & Drinks", barcode = "628004"),
            Product(nameAr = "كرواسون فرنسي بالزبدة", nameEn = "French Butter Croissant", price = 12.0, cost = 3.5, stock = 15, categoryAr = "المخبوزات والحلويات", categoryEn = "Bakery & Desserts", barcode = "628005"),
            Product(nameAr = "كعكة الشوكولاتة الفاخرة", nameEn = "Double Chocolate Fudge Cake", price = 24.0, cost = 9.0, stock = 8, categoryAr = "المخبوزات والحلويات", categoryEn = "Bakery & Desserts", barcode = "628006"),
            Product(nameAr = "دونات الفراولة الملونه", nameEn = "Strawberry Sprinkle Donut", price = 8.0, cost = 2.0, stock = 20, categoryAr = "المخبوزات والحلويات", categoryEn = "Bakery & Desserts", barcode = "628007"),
            Product(nameAr = "مياه معبأة باردة", nameEn = "Premium Nestled Water", price = 1.5, cost = 0.4, stock = 200, categoryAr = "وجبات خفيفة ومواد غذائية", categoryEn = "Snacks & Groceries", barcode = "628008"),
            Product(nameAr = "رقائق بطاطس مملحة", nameEn = "Salted Potato Chips", price = 5.0, cost = 2.2, stock = 50, categoryAr = "وجبات خفيفة ومواد غذائية", categoryEn = "Snacks & Groceries", barcode = "628009"),
            Product(nameAr = "عصير البرتقال الطازج", nameEn = "Fresh Squeezed Orange Juice", price = 14.0, cost = 4.0, stock = 18, categoryAr = "القهوة والمشروبات", categoryEn = "Coffee & Drinks", barcode = "628010")
        )
        for (product in demoItems) {
            repository.insertProduct(product)
        }
        addLog("Demo database prepopulated with 10 billing items.")
    }

    // Auth Actions
    fun submitPinCode() {
        viewModelScope.launch {
            val user = repository.getUserByPin(typingPin.value)
            if (user != null) {
                currentUser.value = user
                loginError.value = null
                typingPin.value = ""
                addLog("Login verified: ${user.username} entered as role '[${user.role}]'")
            } else {
                loginError.value = "Authentication Failed: Incorrect PIN"
                typingPin.value = ""
                addLog("Security alert: Unauthorized access attempt.")
            }
        }
    }

    fun logout() {
        val user = currentUser.value
        currentUser.value = null
        typingPin.value = ""
        addLog("User '${user?.username}' cleared session.")
    }

    fun createNewUser(user: User) {
        viewModelScope.launch {
            repository.insertUser(user)
            addLog("Admin enrolled user '${user.username}' as role '${user.role}'")
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            repository.deleteUser(user)
            addLog("Admin removed user record for '${user.username}'")
        }
    }

    // CRM Actions
    fun saveNewCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.insertCustomer(customer)
            addLog("CRM synchronized profile: '${customer.name}' - ${customer.phone}")
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
            if (selectedCustomer.value?.id == customer.id) {
                selectedCustomer.value = null
            }
            addLog("CRM purged record for: '${customer.name}'")
        }
    }

    fun selectDiscountCustomer(customer: Customer?) {
        selectedCustomer.value = customer
        if (customer != null) {
            customerName.value = customer.name
            addLog("Discount customer loaded: '${customer.name}'. Eligible for VIP benefits.")
        } else {
            customerName.value = ""
            addLog("CRM customer unlinked from current seat.")
        }
    }

    // Calculate applied discounts (e.g., 10% discount for customers with >= 50 reward points/purchases)
    fun getAppliedDiscountPercentage(): Int {
        val customer = selectedCustomer.value ?: return 0
        return if (customer.points >= 50) 10 else 5 // 10% discount for Loyal Customers, 5% for all other members
    }

    fun getDiscountAmount(): Double {
        val totalWithoutDis = cartItems.sumOf { it.product.price * it.quantity }
        val percentage = getAppliedDiscountPercentage()
        return (totalWithoutDis * percentage) / 100.0
    }

    // Language switcher
    fun setLanguage(lang: String) {
        language.value = lang
    }

    // Cart Management
    fun addToCart(product: Product) {
        if (product.stock <= 0) {
            Toast.makeText(getApplication(), Locales.get("empty_stock_warning", language.value), Toast.LENGTH_SHORT).show()
            return
        }

        val existingIndex = cartItems.indexOfFirst { it.product.id == product.id }
        if (existingIndex != -1) {
            val item = cartItems[existingIndex]
            if (item.quantity + 1 > product.stock) {
                Toast.makeText(getApplication(), Locales.get("empty_stock_warning", language.value), Toast.LENGTH_SHORT).show()
                return
            }
            cartItems[existingIndex] = item.copy(quantity = item.quantity + 1)
        } else {
            cartItems.add(CartItem(product, 1))
        }
    }

    fun decreaseQuantity(product: Product) {
        val index = cartItems.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            val item = cartItems[index]
            if (item.quantity > 1) {
                cartItems[index] = item.copy(quantity = item.quantity - 1)
            } else {
                cartItems.removeAt(index)
            }
        }
    }

    fun removeFromCart(product: Product) {
        cartItems.removeAll { it.product.id == product.id }
    }

    fun clearCart() {
        cartItems.clear()
        customerName.value = ""
        cashPaidAmount.value = ""
        selectedCustomer.value = null
        cardNo.value = ""
        cardExpiry.value = ""
        cardCvc.value = ""
        payPalEmail.value = ""
        fawryReferenceNumber.value = null
        gatewayTxId.value = null
    }

    fun getCartTotal(): Double {
        val totalWithoutDis = cartItems.sumOf { it.product.price * it.quantity }
        return (totalWithoutDis - getDiscountAmount()).coerceAtLeast(0.0)
    }

    fun getCartItemCount(): Int {
        return cartItems.sumOf { it.quantity }
    }

    // Simulate Barcode Scan adding item
    fun simulateBarcodeScan(barcode: String): Boolean {
        var found = false
        val products = allProducts.value
        val product = products.find { it.barcode == barcode }
        if (product != null) {
            addToCart(product)
            addLog("Barcode Scan Hit: [${product.nameEn}] added to order.")
            found = true
        } else {
            addLog("Barcode Scan Miss: No product with barcode $barcode found.")
        }
        return found
    }

    // Product CRUD Operations
    fun saveProduct(
        id: Int,
        nameAr: String,
        nameEn: String,
        price: Double,
        cost: Double,
        stock: Int,
        categoryAr: String,
        categoryEn: String,
        barcode: String?
    ) {
        viewModelScope.launch {
            val product = Product(
                id = if (id == 0) 0 else id,
                nameAr = nameAr,
                nameEn = nameEn,
                price = price,
                cost = cost,
                stock = stock,
                categoryAr = categoryAr,
                categoryEn = categoryEn,
                barcode = barcode.orEmpty().trim().ifEmpty { null }
            )
            repository.insertProduct(product)
            addLog("Product catalog saved: [${nameEn}] / [${nameAr}]")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            // Remove from cart if present
            cartItems.removeAll { it.product.id == product.id }
            addLog("Product catalog deleted: [${product.nameEn}]")
        }
    }

    // Simulated API Online Card/Wallet Charging
    fun triggerOnlineGatewayTransaction(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isGatewayProcessing.value = true
            val method = paymentMethod.value
            addLog("Connecting to secure backend server for $method checkout API...")
            kotlinx.coroutines.delay(1800) // Simulated secure handshake lag
            
            val randomTx = "TX_" + (1000000..9999999).random()
            gatewayTxId.value = randomTx
            
            if (method == "Fawry") {
                val refNo = (100000000000..999999999999).random()
                fawryReferenceNumber.value = refNo.toString()
                addLog("Fawry Direct Payment generated. Reference Number: $refNo")
            } else {
                addLog("$method transaction authorized. Ticket Reference: $randomTx")
            }
            
            isGatewayProcessing.value = false
            onSuccess()
        }
    }

    // Billing/Checkout Completer
    fun completeCheckout(): Invoice? {
        if (cartItems.isEmpty()) return null

        val total = getCartTotal()
        val pMethod = paymentMethod.value
        val paidAmtStr = cashPaidAmount.value
        val paidAmt = if (pMethod == "Cash") {
            paidAmtStr.toDoubleOrNull() ?: total
        } else {
            total
        }
        val changeAmt = (paidAmt - total).coerceAtLeast(0.0)

        // Generate serial invoice number
        val sdfDate = SimpleDateFormat("yyyyMMdd", Locale.US)
        val formattedDate = sdfDate.format(Date())
        val randomDigits = (1000..9999).random()
        val invNo = "INV-$formattedDate-$randomDigits"

        val snapshots = cartItems.map {
            InvoiceItemSnapshot(
                productId = it.product.id,
                nameAr = it.product.nameAr,
                nameEn = it.product.nameEn,
                price = it.product.price,
                cost = it.product.cost,
                quantity = it.quantity
            )
        }

        val invoice = Invoice(
            invoiceNumber = invNo,
            timestamp = System.currentTimeMillis(),
            totalAmount = total,
            paidAmount = paidAmt,
            changeAmount = changeAmt,
            paymentMethod = if (pMethod != "Cash") "$pMethod (${gatewayTxId.value ?: "Simulator"})" else "Cash",
            items = snapshots,
            customerName = customerName.value.trim().ifEmpty { null }
        )

        viewModelScope.launch {
            repository.insertInvoice(invoice)
            lastGeneratedInvoice.value = invoice
            
            // Generate PDF
            val pdf = PdfInvoiceGenerator.generateReceiptPdf(getApplication(), invoice, language.value)
            latestPdfFile.value = pdf
            
            // Trigger simulated receipts thermal printer
            simulatePrintReceipt(invoice)

            // Clear Cart
            clearCart()
        }

        return invoice
    }

    // Simulated Bluetooth Printers Scan and Connect
    fun fakeScanAndConnectThermalPrinter(printerName: String) {
        viewModelScope.launch {
            printerStatus.value = "Scanning"
            addLog("Searching nearby Bluetooth range for '$printerName'...")
            kotlinx.coroutines.delay(1200)
            printerStatus.value = "Connected"
            connectedPrinterName.value = printerName
            addLog("Bluetooth Device Handshake Success: Secured connection with '$printerName'")
        }
    }

    fun disconnectPrinter() {
        printerStatus.value = "Disconnected"
        connectedPrinterName.value = null
        addLog("Bluetooth Connection Released.")
    }

    // Simulates sending ESC/POS streams to thermal print buffers
    private fun simulatePrintReceipt(invoice: Invoice) {
        val printer = connectedPrinterName.value ?: "Virtual Thermal Roll"
        addLog("---- INITIATING PRINT ON: $printer ----")
        addLog("[CMD: ESC-POS Initialize 1B 40]")
        addLog("STORE SPEC: SMART POS - Clean Minimalism edition")
        addLog("VAT REG NO: 310123456700003")
        addLog("INV NUM: ${invoice.invoiceNumber}")
        addLog("STAMP COORDS: ${Date(invoice.timestamp)}")
        
        for (item in invoice.items) {
            val name = if (language.value == "ar") item.nameAr else item.nameEn
            addLog("ITEM: $name x${item.quantity} -> (Total: ${String.format(Locale.US, "%.2f", item.price * item.quantity)})")
        }
        
        addLog("TOTAL BILL: ${String.format(Locale.US, "%.2f", invoice.totalAmount)} ${if (language.value == "ar") "ريال" else "SAR"}")
        addLog("[CMD: Cut Paper Feed 1D 56 01]")
        addLog("---- RECEIPT DISPATCH COMPLETE ----")
    }

    fun testPrintSamplePage() {
        val printer = connectedPrinterName.value ?: "Virtual Printer"
        addLog("---- PRINT TEST PAGE: $printer ----")
        addLog("[ESC/POS INIT]")
        addLog("  SMART POS ARABIC/ENGLISH TERMINAL   ")
        addLog("  DEVICE CONNECTED SUCCESSFULLY       ")
        addLog("  ==================================  ")
        addLog("  LATENCY: 12ms | STATUS: PAPER-OK   ")
        addLog("[ESC/POS FEED CUT]")
        addLog("---- TEST PAGE DISPATCH COMPLETE ----")
    }

    private fun addLog(message: String) {
        val currentList = printerLogs.value.toMutableList()
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        currentList.add(0, "[$timestamp] $message")
        printerLogs.value = currentList
    }

    fun clearDatabaseData() {
        viewModelScope.launch {
            repository.clearAllData()
            // Reload default products
            loadDemoProducts()
            loadDefaultUsers()
            loadDemoCustomers()
            addLog("Database reset completed successfully.")
        }
    }
}
