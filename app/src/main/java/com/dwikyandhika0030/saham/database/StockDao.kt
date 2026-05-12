package com.dwikyandhika0030.saham.database

import androidx.room.*
import com.dwikyandhika0030.saham.model.Stock
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {

    @Query("SELECT * FROM stocks ORDER BY id DESC")
    fun getAllStocks(): Flow<List<Stock>>

    @Query("SELECT * FROM stocks WHERE id = :id")
    fun getStockById(id: Int): Flow<Stock?>

    @Query("""
        SELECT * FROM stocks 
        WHERE ticker LIKE '%' || :query || '%' 
        OR name LIKE '%' || :query || '%' 
        ORDER BY id DESC
    """)
    fun searchStocks(query: String): Flow<List<Stock>>

    @Query("SELECT SUM(buyPrice * quantity * 100) FROM stocks")
    fun getTotalInvestment(): Flow<Double?>

    @Query("SELECT SUM(currentPrice * quantity * 100) FROM stocks")
    fun getTotalCurrentValue(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM stocks")
    fun getStockCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: Stock)

    @Update
    suspend fun updateStock(stock: Stock)

    @Delete
    suspend fun deleteStock(stock: Stock)
}