package br.edu.fatecpg.appcadastrousuario.utils

import android.util.Patterns

object Validator {

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Senha forte: mínimo 6 caracteres, ao menos 1 letra e 1 número
     */
    fun isValidPassword(password: String): Boolean {
        if (password.length < 6) return false
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        return hasLetter && hasDigit
    }

    fun isValidName(name: String): Boolean {
        return name.trim().length >= 3
    }

    fun passwordsMatch(password: String, confirm: String): Boolean {
        return password == confirm
    }
}
