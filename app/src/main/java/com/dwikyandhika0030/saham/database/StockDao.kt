package com.dwikyandhika0030.saham.database

import androidx.room.*
import com.dwikyandhika0030.saham.model.Stock
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {


    @Query("SELECT * FROM stocks WHERE deletedAt IS NULL ORDER BY id DESC")
    fun getAllStocks(): Flow<List<Stock>>

    @Query("SELECT * FROM stocks WHERE id = :id")
    fun getStockById(id: Int): Flow<Stock?>

    @Query("""
        SELECT * FROM stocks 
        WHERE deletedAt IS NULL
        AND (ticker LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%')
        ORDER BY id DESC
    """)
    fun searchStocks(query: String): Flow<List<Stock>>


    @Query("""
        SELECT * FROM stocks WHERE deletedAt IS NULL
        ORDER BY ((currentPrice - buyPrice) / buyPrice) DESC
    """)
    fun getTopGainers(): Flow<List<Stock>>

    @Query("""
        SELECT * FROM stocks WHERE deletedAt IS NULL
        ORDER BY ((currentPrice - buyPrice) / buyPrice) ASC
    """)
    fun getTopLosers(): Flow<List<Stock>>


    @Query("SELECT * FROM stocks WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun getDeletedStocks(): Flow<List<Stock>>

    @Query("SELECT SUM(buyPrice * quantity * 100) FROM stocks WHERE deletedAt IS NULL")
    fun getTotalInvestment(): Flow<Double?>

    @Query("SELECT SUM(currentPrice * quantity * 100) FROM stocks WHERE deletedAt IS NULL")
    fun getTotalCurrentValue(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM stocks WHERE deletedAt IS NULL")
    fun getStockCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: Stock)

    @Update
    suspend fun updateStock(stock: Stock)


    @Query("UPDATE stocks SET deletedAt = :time WHERE id = :id")
    suspend fun softDelete(id: Int, time: Long = System.currentTimeMillis())


    @Query("UPDATE stocks SET deletedAt = NULL WHERE id = :id")
    suspend fun restoreStock(id: Int)


    @Delete
    suspend fun deleteStock(stock: Stock)


    @Query("DELETE FROM stocks WHERE deletedAt IS NOT NULL")
    suspend fun emptyRecycleBin()
}