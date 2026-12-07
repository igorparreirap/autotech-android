package com.autotech.android.domain

import java.security.SecureRandom
import java.util.Random

// #TCC recuperacao de senha / codigo de 6 numeros / validade 15 minutos / tentativas
object PasswordResetRules {

    const val CODE_LENGTH = 6
    const val VALIDITY_MILLIS = 15 * 60 * 1000L
    const val MAX_ATTEMPTS = 5
    const val RESEND_COOLDOWN_MILLIS = 60 * 1000L

    data class Pending(val codeHash: String, val sentAtMillis: Long, val attempts: Int)

    enum class State { NONE, VALID, EXPIRED, BLOCKED }

    fun newCode(random: Random = SecureRandom()): String =
        (1..CODE_LENGTH).joinToString("") { random.nextInt(10).toString() }

    fun isCodeFormat(code: String): Boolean = code.length == CODE_LENGTH && code.all { it.isDigit() }

    fun state(pending: Pending?, now: Long): State = when {
        pending == null -> State.NONE
        now - pending.sentAtMillis > VALIDITY_MILLIS -> State.EXPIRED
        pending.attempts >= MAX_ATTEMPTS -> State.BLOCKED
        else -> State.VALID
    }

    fun secondsUntilResend(lastSentAtMillis: Long?, now: Long): Long {
        if (lastSentAtMillis == null) return 0
        val left = lastSentAtMillis + RESEND_COOLDOWN_MILLIS - now
        return if (left <= 0) 0 else (left + 999) / 1000
    }

    fun attemptsLeft(attempts: Int): Int = (MAX_ATTEMPTS - attempts).coerceAtLeast(0)
}
