package com.example.testfintech.model

data class Currency(
    val code: String,
    val name: String
) {
    companion object {
        val USD = Currency("USD", "United States Dollar")
        val AED = Currency("AED", "United Arab Emirates Dirham")

        val FALLBACK_LIST = listOf(
            USD,
            AED,
            Currency("EUR", "Euro"),
            Currency("GBP", "British Pound Sterling"),
            Currency("JPY", "Japanese Yen"),
            Currency("AUD", "Australian Dollar"),
            Currency("CAD", "Canadian Dollar"),
            Currency("CHF", "Swiss Franc"),
            Currency("CNY", "Chinese Yuan"),
            Currency("SEK", "Swedish Krona")
        )
    }
}
