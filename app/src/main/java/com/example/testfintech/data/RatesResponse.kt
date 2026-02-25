package com.example.testfintech.data

import com.google.gson.annotations.SerializedName

data class RatesResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("base") val base: String,
    @SerializedName("rates") val rates: Map<String, Double>
)
