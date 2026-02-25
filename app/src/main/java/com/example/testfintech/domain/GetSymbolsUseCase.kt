package com.example.testfintech.domain

import com.example.testfintech.data.ExchangeRateRepository
import com.example.testfintech.model.Currency
import javax.inject.Inject

class GetSymbolsUseCase @Inject constructor(
    private val repository: ExchangeRateRepository
) {
    suspend operator fun invoke(): List<Currency> = repository.getSymbols()
}
