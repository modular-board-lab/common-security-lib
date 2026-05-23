package com.dbwp031.common.security

class MissingUserContextException(
    message: String = "Gateway user context headers are missing or incomplete.",
) : RuntimeException(message)
