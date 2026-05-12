package com.dwikyandhika0030.saham.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stocks")
data class Stock(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val ticker: String,
    val name: String,
    val buyPrice: Double,
    val currentPrice: Double,
    val quantity: Int,
    val sector: String = "",
    val notes: String = "",
    val buyDate: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null  // ✅ null = aktif, ada nilai = di recycle bin
) {
    val totalInvestment: Double  get() = buyPrice * quantity * 100
    val currentValue: Double     get() = currentPrice * quantity * 100
    val profitLoss: Double       get() = currentValue - totalInvestment
    val profitLossPercent: Double get() =
        if (totalInvestment != 0.0) (profitLoss / totalInvestment) * 100 else 0.0
    val isProfit: Boolean        get() = profitLoss >= 0
}