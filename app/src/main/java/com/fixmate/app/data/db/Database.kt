package com.fixmate.app.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.fixmate.app.data.Booking
import com.fixmate.app.data.Pro
import com.fixmate.app.data.Setting
import com.fixmate.app.data.User

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun byEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun byId(id: Int): User?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    suspend fun countByRole(role: String): Int

    @Insert
    suspend fun insert(user: User): Long

    @Update
    suspend fun update(user: User)
}

@Dao
interface ProDao {
    @Query("SELECT * FROM pros ORDER BY id")
    suspend fun all(): List<Pro>

    @Query("SELECT MAX(id) FROM pros")
    suspend fun maxId(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pro: Pro)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(pros: List<Pro>)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY id DESC")
    suspend fun all(): List<Booking>

    @Query("SELECT MAX(id) FROM bookings")
    suspend fun maxId(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(booking: Booking)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(bookings: List<Booking>)
}

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings")
    suspend fun all(): List<Setting>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(setting: Setting)
}

@Database(
    entities = [User::class, Pro::class, Booking::class, Setting::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun proDao(): ProDao
    abstract fun bookingDao(): BookingDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "mistrigo.db")
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
    }
}
