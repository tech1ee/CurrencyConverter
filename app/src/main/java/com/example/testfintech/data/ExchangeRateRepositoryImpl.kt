package com.example.testfintech.data

import com.example.testfintech.model.Currency
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import javax.inject.Inject

class ExchangeRateRepositoryImpl @Inject constructor(
    private val api: ExchangeRateApi
) : ExchangeRateRepository {

    private val mutex = Mutex()
    private var cachedSymbols: List<Currency>? = null
    private var cachedBase: String? = null
    private var cachedRates: Map<String, Double> = emptyMap()

    override suspend fun getSymbols(): List<Currency> = mutex.withLock {
        cachedSymbols?.let { return it }

        return try {
            val response = api.getSymbols()
            if (!response.success) throw IOException("API returned success=false")
            val symbols = response.symbols
                .map { (code, name) -> Currency(code, name) }
                .sortedBy { it.code }
            cachedSymbols = symbols
            symbols
        } catch (e: IOException) {
            Currency.FALLBACK_LIST
        }
    }

    override suspend fun getRates(base: String): Map<String, Double> = mutex.withLock {
        if (base == cachedBase && cachedRates.isNotEmpty()) return cachedRates

        return try {
            val response = api.getRates(base)
            if (!response.success) throw IOException("API returned success=false")
            cachedBase = base
            cachedRates = response.rates
            cachedRates
        } catch (e: IOException) {
            getFallbackRates(base)
        }
    }

    private fun getFallbackRates(base: String): Map<String, Double> {
        val usdRates = mapOf(
            "USD" to 1.0, "EUR" to 0.92, "GBP" to 0.79,
            "JPY" to 149.50, "AUD" to 1.53, "CAD" to 1.36,
            "CHF" to 0.88, "CNY" to 7.24, "SEK" to 10.42,
            "NZD" to 1.64, "AED" to 3.67
        )
        val baseRate = usdRates[base] ?: return emptyMap()
        return usdRates
            .filterKeys { it != base }
            .mapValues { (_, rate) -> rate / baseRate }
    }
}
