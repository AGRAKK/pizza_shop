package com.example.pizzashop.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.pizzashop.data.model.Pizza
import kotlinx.coroutines.flow.Flow

@Dao
interface PizzaDao {
    @Query("SELECT * FROM pizzas")
    fun getAllPizzas(): Flow<List<Pizza>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pizzas: List<Pizza>)
}