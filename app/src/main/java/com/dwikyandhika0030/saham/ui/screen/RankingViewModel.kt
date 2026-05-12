package com.dwikyandhika0030.saham.ui.screen

import androidx.lifecycle.ViewModel
import com.dwikyandhika0030.saham.database.StockDao
import com.dwikyandhika0030.saham.model.Stock
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted

class RankingViewModel(private val dao: StockDao) : ViewModel() {

    val topGainers: StateFlow<List<Stock>> = dao.getTopGainers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topLosers: StateFlow<List<Stock>> = dao.getTopLosers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}