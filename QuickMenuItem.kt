package com.galaxy.project

/**
 * Model untuk satu item di grid Quick Menu Dashboard.
 */
data class QuickMenuItem(
    val icon: String,
    val title: String,
    val targetActivity: Class<*>?
)
