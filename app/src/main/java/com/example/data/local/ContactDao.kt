package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ContactItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY isFavorite DESC, name ASC")
    fun getAllContacts(): Flow<List<ContactItem>>

    @Query("SELECT * FROM contacts WHERE name LIKE '%' || :name || '%' LIMIT 1")
    suspend fun findContactByName(name: String): ContactItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactItem): Long

    @Update
    suspend fun updateContact(contact: ContactItem)

    @Delete
    suspend fun deleteContact(contact: ContactItem)
}
