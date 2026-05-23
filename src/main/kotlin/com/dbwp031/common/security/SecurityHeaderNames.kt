package com.dbwp031.common.security

object SecurityHeaderNames {
    const val USER_ID = "X-User-Id"
    const val USER_EMAIL = "X-User-Email"
    const val USER_ROLES = "X-User-Roles"
    const val ACCOUNT_STATUS = "X-Account-Status"

    val USER_CONTEXT_HEADERS: List<String> = listOf(
        USER_ID,
        USER_EMAIL,
        USER_ROLES,
        ACCOUNT_STATUS,
    )
}
