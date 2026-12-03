package com.example.data.model

data class MarketRate(
    val symbol: String,
    val name: String,
    val priceGhs: Double,
    val priceUsd: Double,
    val change24h: Double,
    val high24hGhs: Double,
    val low24hGhs: Double,
    val volume24hUsd: String
)
