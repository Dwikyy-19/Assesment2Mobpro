package com.dwikyandhika0030.saham.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwikyandhika0030.saham.database.StockDao
import com.dwikyandhika0030.saham.model.Stock
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecycleViewModel(private val dao: StockDao) : ViewModel() {

    val deletedStocks: StateFlow<List<Stock>> = dao.getDeletedStocks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun restore(stock: Stock) = viewModelScope.launch { dao.restoreStock(stock.id) }

    fun deletePermanent(stock: Stock) = viewModelScope.launch { dao.deleteStock(stock) }

    fun emptyBin() = viewModelScope.launch { dao.emptyRecycleBin() }
}