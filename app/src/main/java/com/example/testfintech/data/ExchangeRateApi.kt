package com.example.testfintech.data

import retrofit2.http.GET
import retrofit2.http.Query

interface ExchangeRateApi {

    @GET("exchangerates_data/symbols")
    suspend fun getSymbols(): SymbolsResponse

    @GET("exchangerates_data/latest")
    suspend fun getRates(@Query("base") base: String): RatesResponse
}
