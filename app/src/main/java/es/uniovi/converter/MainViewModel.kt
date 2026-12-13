package es.uniovi.converter

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _exchangeRateInfo = MutableLiveData(ExchangeRateInfo(1.16, "por defecto"))
    val exchangeRateInfo: LiveData<ExchangeRateInfo> = _exchangeRateInfo

    var yaDescargado: Boolean = false

    init {
        Log.d("MainViewModel", "ViewModel created! Fetching data...")
    }

    fun fetchExchangeRate() {
        if (yaDescargado) return

        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.convert("EUR", "USD", 1.0)
                val exchangeRateResponse = response.body()
                if (!response.isSuccessful || exchangeRateResponse == null) {
                    Log.e("MainViewModel", "Error al obtener el cambio: ${response.code()}")
                    return@launch
                }
                val nuevoCambio = ExchangeRateInfo(
                    rate = exchangeRateResponse.rates.USD,
                    date = exchangeRateResponse.date
                )
                _exchangeRateInfo.postValue(nuevoCambio)
                yaDescargado = true
                Log.d("MainViewModel", "Cambio actualizado: ${nuevoCambio.rate} (${nuevoCambio.date})")
            } catch (e: Exception) {
                Log.e("MainViewModel", "Excepción al obtener el cambio", e)
            }
        }
    }
}