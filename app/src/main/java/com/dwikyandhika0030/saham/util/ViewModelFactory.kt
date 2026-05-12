package com.dwikyandhika0030.saham.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dwikyandhika0030.saham.database.StockDao
import com.dwikyandhika0030.saham.ui.screen.*

class ViewModelFactory(private val dao: StockDao) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(MainViewModel::class.java)    -> MainViewModel(dao) as T
        modelClass.isAssignableFrom(DetailViewModel::class.java)  -> DetailViewModel(dao) as T
        modelClass.isAssignableFrom(RankingViewModel::class.java) -> RankingViewModel(dao) as T
        modelClass.isAssignableFrom(RecycleViewModel::class.java) -> RecycleViewModel(dao) as T
        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}