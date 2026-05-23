package com.dbwp031.common.security

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.assertThrows
import org.springframework.core.MethodParameter
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.web.context.request.ServletWebRequest

class CurrentUserArgumentResolverTest {
    private val resolver = CurrentUserArgumentResolver()

    @Test
    fun `supports CurrentUser annotated UserContext parameters`() {
        assertTrue(resolver.supportsParameter(methodParameter("securedEndpoint", 0)))
    }

    @Test
    fun `does not support unannotated UserContext parameters`() {
        assertFalse(resolver.supportsParameter(methodParameter("unannotatedEndpoint", 0)))
    }

    @Test
    fun `resolves user context from gateway headers`() {
        val request = MockHttpServletRequest().apply {
            addHeader(SecurityHeaderNames.USER_ID, "1")
            addHeader(SecurityHeaderNames.USER_EMAIL, "user@example.com")
            addHeader(SecurityHeaderNames.USER_ROLES, "USER, ADMIN")
            addHeader(SecurityHeaderNames.ACCOUNT_STATUS, "ACTIVE")
        }

        val userContext = resolver.resolveArgument(
            methodParameter("securedEndpoint", 0),
            null,
            ServletWebRequest(request),
            null,
        ) as UserContext

        assertEquals("1", userContext.userId)
        assertEquals("user@example.com", userContext.email)
        assertEquals(listOf("USER", "ADMIN"), userContext.roles)
        assertEquals("ACTIVE", userContext.accountStatus)
    }

    @Test
    fun `throws when required user context header is missing`() {
        val request = MockHttpServletRequest()

        assertThrows<MissingUserContextException> {
            resolver.resolveArgument(
                methodParameter("securedEndpoint", 0),
                null,
                ServletWebRequest(request),
                null,
            )
        }
    }

    @Test
    fun `returns null when optional user context is absent`() {
        val request = MockHttpServletRequest()

        val userContext = resolver.resolveArgument(
            methodParameter("optionalEndpoint", 0),
            null,
            ServletWebRequest(request),
            null,
        )

        assertNull(userContext)
    }

    @Suppress("unused")
    private fun securedEndpoint(@CurrentUser userContext: UserContext) = userContext

    @Suppress("unused")
    private fun unannotatedEndpoint(userContext: UserContext) = userContext

    @Suppress("unused")
    private fun optionalEndpoint(@CurrentUser(required = false) userContext: UserContext?) = userContext

    private fun methodParameter(methodName: String, parameterIndex: Int): MethodParameter =
        MethodParameter(
            this::class.java.getDeclaredMethod(methodName, UserContext::class.java),
            parameterIndex,
        )
}
