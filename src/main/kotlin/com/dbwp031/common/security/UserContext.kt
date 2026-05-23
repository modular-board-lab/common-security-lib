package com.dbwp031.common.security

data class UserContext(
    val userId: String,
    val email: String,
    val roles: List<String>,
    val accountStatus: String,
)
