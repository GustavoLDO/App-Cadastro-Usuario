package br.edu.fatecpg.appcadastrousuario.utils

import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

object FirebaseErrorTranslator {

    fun translate(e: Throwable?): String {
        return when (e) {
            is FirebaseAuthWeakPasswordException ->
                "Senha muito fraca. Use ao menos 6 caracteres com letras e números."
            is FirebaseAuthInvalidCredentialsException ->
                "Email ou senha inválidos."
            is FirebaseAuthUserCollisionException ->
                "Já existe uma conta cadastrada com este email."
            is FirebaseAuthInvalidUserException ->
                "Usuário não encontrado ou desativado."
            else -> e?.localizedMessage ?: "Ocorreu um erro inesperado. Tente novamente."
        }
    }
}
