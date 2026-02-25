package com.example.testfintech.data

import com.example.testfintech.model.Currency

interface ExchangeRateRepository {
    suspend fun getSymbols(): List<Currency>
    suspend fun getRates(base: String): Map<String, Double>
}
