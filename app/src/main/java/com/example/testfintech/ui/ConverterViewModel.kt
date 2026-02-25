package com.example.testfintech.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testfintech.domain.ConvertCurrencyUseCase
import com.example.testfintech.domain.GetSymbolsUseCase
import com.example.testfintech.model.Currency
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ConversionResult {
    data object Idle : ConversionResult
    data object Loading : ConversionResult
    data class Success(val value: String) : ConversionResult
    data class Error(val message: String) : ConversionResult
}

data class ConverterUiState(
    val currencies: List<Currency> = Currency.FALLBACK_LIST,
    val baseCurrency: Currency = Currency.USD,
    val targetCurrency: Currency = Currency.AED,
    val amount: String = "",
    val conversion: ConversionResult = ConversionResult.Idle
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class ConverterViewModel @Inject constructor(
    private val getSymbols: GetSymbolsUseCase,
    private val convertCurrency: ConvertCurrencyUseCase
) : ViewModel() {

    private val currencies = MutableStateFlow(Currency.FALLBACK_LIST)
    private val baseCurrency = MutableStateFlow(Currency.USD)
    private val targetCurrency = MutableStateFlow(Currency.AED)
    private val amount = MutableStateFlow("")

    private val conversionResult: StateFlow<ConversionResult> =
        combine(amount, baseCurrency, targetCurrency) { amt, base, target ->
            Triple(amt, base, target)
        }
            .distinctUntilChanged()
            .debounce(500L)
            .flatMapLatest { (amt, base, target) ->
                flow {
                    val parsed = amt.toDoubleOrNull()
                    if (parsed == null || parsed <= 0.0) {
                        emit(ConversionResult.Idle)
                        return@flow
                    }
                    emit(ConversionResult.Loading)
                    try {
                        val result = convertCurrency(base.code, target.code, parsed)
                        emit(ConversionResult.Success("%.2f".format(result)))
                    } catch (e: Exception) {
                        emit(ConversionResult.Error(e.message ?: "Conversion failed"))
                    }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConversionResult.Idle)

    val uiState: StateFlow<ConverterUiState> =
        combine(currencies, baseCurrency, targetCurrency, amount, conversionResult) { curr, base, target, amt, result ->
            ConverterUiState(
                currencies = curr,
                baseCurrency = base,
                targetCurrency = target,
                amount = amt,
                conversion = result
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ConverterUiState())

    init {
        loadSymbols()
    }

    fun setBaseCurrency(currency: Currency) {
        baseCurrency.value = currency
    }

    fun setTargetCurrency(currency: Currency) {
        targetCurrency.value = currency
    }

    fun setAmount(value: String) {
        amount.value = value
    }

    private fun loadSymbols() {
        viewModelScope.launch {
            try {
                currencies.value = getSymbols()
            } catch (_: Exception) { }
        }
    }
}
