package com.dwikyandhika0030.saham.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwikyandhika0030.saham.database.StockDao
import com.dwikyandhika0030.saham.model.Stock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(private val dao: StockDao) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val stocks: StateFlow<List<Stock>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) dao.getAllStocks() else dao.searchStocks(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalInvestment: StateFlow<Double> = dao.getTotalInvestment()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalCurrentValue: StateFlow<Double> = dao.getTotalCurrentValue()
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val stockCount: StateFlow<Int> = dao.getStockCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalProfitLoss: StateFlow<Double> =
        combine(totalCurrentValue, totalInvestment) { cur, inv -> cur - inv }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalProfitLossPercent: StateFlow<Double> =
        combine(totalProfitLoss, totalInvestment) { pl, inv ->
            if (inv != 0.0) (pl / inv) * 100 else 0.0
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun insertStock(stock: Stock) = viewModelScope.launch { dao.insertStock(stock) }

    // ✅ soft delete
    fun deleteStock(stock: Stock) = viewModelScope.launch { dao.softDelete(stock.id) }
}