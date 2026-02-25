package com.example.testfintech.domain

import com.example.testfintech.data.ExchangeRateRepository
import java.io.IOException
import javax.inject.Inject

class ConvertCurrencyUseCase @Inject constructor(
    private val repository: ExchangeRateRepository
) {
    suspend operator fun invoke(base: String, target: String, amount: Double): Double {
        val rates = repository.getRates(base)
        val rate = rates[target]
            ?: throw IOException("Exchange rate not available for $target")
        return amount * rate
    }
}
