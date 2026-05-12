package com.dwikyandhika0030.saham.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwikyandhika0030.saham.database.StockDao
import com.dwikyandhika0030.saham.model.Stock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel(private val dao: StockDao) : ViewModel() {

    private val _stock = MutableStateFlow<Stock?>(null)
    val stock: StateFlow<Stock?> = _stock

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _updateSuccess = MutableStateFlow(false)
    val updateSuccess: StateFlow<Boolean> = _updateSuccess

    fun loadStock(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            dao.getStockById(id).collect { s ->
                _stock.value = s
                _isLoading.value = false
            }
        }
    }

    fun updateStock(stock: Stock) {
        viewModelScope.launch {
            dao.updateStock(stock)
            _updateSuccess.value = true
        }
    }

    fun resetUpdateSuccess() { _updateSuccess.value = false }

    // ✅ soft delete
    fun deleteStock(stock: Stock, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            dao.softDelete(stock.id)
            onDone()
        }
    }
}