package com.galaxy.project

/**
 * Model data dummy untuk satu saham/aset di section Market.
 */
data class MarketItem(
    val icon: String,
    val name: String,
    val code: String,
    val price: String,
    val changePercent: Double
)
