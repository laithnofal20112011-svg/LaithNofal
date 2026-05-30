package com.example.data

import androidx.room.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

data class InvoiceItemSnapshot(
    val productId: Int,
    val nameAr: String,
    val nameEn: String,
    val price: Double,
    val cost: Double,
    val quantity: Int
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val timestamp: Long,
    val totalAmount: Double,
    val paidAmount: Double,
    val changeAmount: Double,
    val paymentMethod: String, // "Cash" or "Card"
    val items: List<InvoiceItemSnapshot>,
    val customerName: String? = null
)

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY timestamp DESC")
    fun getAllInvoices(): Flow<List<Invoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice)

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getInvoiceById(id: Int): Invoice?

    @Query("DELETE FROM invoices")
    suspend fun deleteAllInvoices()
}

class Converters {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, InvoiceItemSnapshot::class.java)
    private val adapter = moshi.adapter<List<InvoiceItemSnapshot>>(listType)

    @TypeConverter
    fun fromJson(json: String?): List<InvoiceItemSnapshot>? {
        if (json.isNullOrEmpty()) return emptyList()
        return try {
            adapter.fromJson(json)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun toJson(list: List<InvoiceItemSnapshot>?): String {
        return adapter.toJson(list ?: emptyList())
    }
}
