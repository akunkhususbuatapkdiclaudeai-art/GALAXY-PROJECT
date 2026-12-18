package com.galaxy.project

/**
 * Model satu catatan pengguna.
 */
data class NoteItem(
    val id: Long,
    val text: String,
    val createdAt: Long
)
