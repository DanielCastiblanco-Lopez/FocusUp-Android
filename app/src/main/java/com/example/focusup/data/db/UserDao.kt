package com.example.focusup.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.focusup.data.User

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE email = :email COLLATE NOCASE LIMIT 1")
    fun findByEmail(email: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(user: User)

    @Update
    fun update(user: User)

    @Delete
    fun delete(user: User)
}
