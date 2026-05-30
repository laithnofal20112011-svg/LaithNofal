package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val pinCode: String, // 4 digit PIN
    val role: String, // "Admin", "Accountant", "Salesperson"
    val permissions: String // e.g. "FULL_ACCESS" or "SELL,VIEW_REPORTS"
)

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY username ASC")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE pinCode = :pin LIMIT 1")
    suspend fun getUserByPin(pin: String): User?
}
