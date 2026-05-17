package com.umesh.passlock.domain.model

/** Decrypted password entry exposed to the UI layer. */
data class PasswordEntry(
    val id: Long = 0,
    val serviceName: String,
    val username: String,
    val password: String,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long,
)

/** List item with decrypted username for home screen preview. */
data class PasswordEntryListItem(
    val id: Long,
    val serviceName: String,
    val username: String,
    val updatedAt: Long,
)
