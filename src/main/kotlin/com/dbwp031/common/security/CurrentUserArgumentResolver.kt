package com.dbwp031.common.security

import org.springframework.core.MethodParameter
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.method.support.ModelAndViewContainer

class CurrentUserArgumentResolver : HandlerMethodArgumentResolver {

    override fun supportsParameter(parameter: MethodParameter): Boolean =
        parameter.hasParameterAnnotation(CurrentUser::class.java) &&
            UserContext::class.java.isAssignableFrom(parameter.parameterType)

    override fun resolveArgument(
        parameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?,
    ): Any? {
        val currentUser = parameter.getParameterAnnotation(CurrentUser::class.java)
        val userId = webRequest.getRequiredHeader(SecurityHeaderNames.USER_ID, currentUser)
        val email = webRequest.getRequiredHeader(SecurityHeaderNames.USER_EMAIL, currentUser)
        val roles = webRequest.getRequiredHeader(SecurityHeaderNames.USER_ROLES, currentUser)
        val accountStatus = webRequest.getRequiredHeader(SecurityHeaderNames.ACCOUNT_STATUS, currentUser)

        if (listOf(userId, email, roles, accountStatus).all { it == null }) {
            return null
        }

        if (listOf(userId, email, roles, accountStatus).any { it == null }) {
            throw MissingUserContextException()
        }

        return UserContext(
            userId = userId ?: throw MissingUserContextException(),
            email = email ?: throw MissingUserContextException(),
            roles = (roles ?: throw MissingUserContextException()).split(",")
                .map(String::trim)
                .filter(String::isNotBlank),
            accountStatus = accountStatus ?: throw MissingUserContextException(),
        )
    }

    private fun NativeWebRequest.getRequiredHeader(
        name: String,
        currentUser: CurrentUser?,
    ): String? {
        val value = getHeader(name)?.takeIf(String::isNotBlank)
        if (value == null && currentUser?.required != false) {
            throw MissingUserContextException("Required user context header is missing: $name")
        }
        return value
    }
}
