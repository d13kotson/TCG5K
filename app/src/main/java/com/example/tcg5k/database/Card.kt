package com.example.tcg5k.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Entity()
data class Card(
    @PrimaryKey val id: String,
    val setId: String,
    var numObtained: Int
)

@Dao
interface CardDao {
    @Query("SELECT * FROM card WHERE id = :id LIMIT 1")
    fun getCard(id: String): Card?

    @Insert
    suspend fun insertCard(card: Card): Long

    @Update
    suspend fun updateCard(card: Card)

    @Query("SELECT * FROM card WHERE setId = :setId")
    suspend fun getCardsForSet(setId: String): List<Card>

    @Transaction
    fun addCard(cardId: String, setId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val card = getCard(cardId)
            if (card == null) {
                insertCard(
                    Card(
                        id = cardId,
                        setId = setId,
                        numObtained = 1
                    )
                )
            } else {
                card.numObtained++
                updateCard(card)
            }
        }
    }
}