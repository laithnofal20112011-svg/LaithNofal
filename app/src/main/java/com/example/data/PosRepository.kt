package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class PosRepository(
    private val productDao: ProductDao,
    private val invoiceDao: InvoiceDao,
    private val userDao: UserDao,
    private val customerDao: CustomerDao
) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val allInvoices: Flow<List<Invoice>> = invoiceDao.getAllInvoices()
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val allCustomers: Flow<List<Customer>> = customerDao.getAllCustomers()

    suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) {
        productDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
    }

    suspend fun getProductById(id: Int): Product? {
        return productDao.getProductById(id)
    }

    suspend fun getProductByBarcode(barcode: String): Product? {
        return productDao.getProductByBarcode(barcode)
    }

    /**
     * Inserts an invoice, decrements the corresponding product stocks,
     * and updates customer purchase count and statistics if a matching customer is linked.
     */
    suspend fun insertInvoice(invoice: Invoice) {
        // Find if user logged customer in CRM
        invoice.customerName?.let { cName ->
            if (cName.isNotEmpty()) {
                // Find custom customer by matching name (clean check)
                val cleanName = cName.trim()
                allCustomers.firstOrNull()?.find { it.name.equals(cleanName, ignoreCase = true) }?.let { customer ->
                    val updatedPoints = customer.points + (invoice.totalAmount / 10).toInt() // 1 point per 10 currency spent
                    val updatedCount = customer.purchaseCount + 1
                    val updatedTotal = customer.totalSpent + invoice.totalAmount
                    customerDao.insertCustomer(customer.copy(
                        points = updatedPoints,
                        purchaseCount = updatedCount,
                        totalSpent = updatedTotal
                    ))
                }
            }
        }

        // First insert the invoice record
        invoiceDao.insertInvoice(invoice)

        // Then decrement product stock for each purchase snapshot
        for (item in invoice.items) {
            val product = productDao.getProductById(item.productId)
            if (product != null) {
                val newStock = (product.stock - item.quantity).coerceAtLeast(0)
                productDao.updateProduct(product.copy(stock = newStock))
            }
        }
    }

    suspend fun clearAllData() {
        invoiceDao.deleteAllInvoices()
    }

    // --- User Security Handling ---
    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
    }

    suspend fun getUserByUsername(username: String): User? {
        return userDao.getUserByUsername(username)
    }

    suspend fun getUserByPin(pin: String): User? {
        return userDao.getUserByPin(pin)
    }

    // --- Customer DAO Operations ---
    suspend fun insertCustomer(customer: Customer) {
        customerDao.insertCustomer(customer)
    }

    suspend fun deleteCustomer(customer: Customer) {
        customerDao.deleteCustomer(customer)
    }

    suspend fun getCustomerById(id: Int): Customer? {
        return customerDao.getCustomerById(id)
    }

    suspend fun getCustomerByPhone(phone: String): Customer? {
        return customerDao.getCustomerByPhone(phone)
    }
}
