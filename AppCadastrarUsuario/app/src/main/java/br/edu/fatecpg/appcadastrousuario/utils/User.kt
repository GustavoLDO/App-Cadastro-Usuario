package br.edu.fatecpg.appcadastrousuario.utils

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val provider: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
