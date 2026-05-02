package br.edu.fatecpg.appcadastrousuario.utils

import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Centraliza todas as operações de autenticação.
 * Usa coroutines (suspend) para evitar callbacks aninhados.
 */
class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    // ---------- CADASTRO COM EMAIL/SENHA ----------
    suspend fun register(name: String, email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.failure(Exception("Falha ao criar usuário"))

            // Atualiza o displayName no Firebase Auth
            val update = UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build()
            user.updateProfile(update).await()

            // Envia email de verificação
            user.sendEmailVerification().await()

            // Salva no Firestore
            saveUserToFirestore(
                User(
                    uid = user.uid,
                    name = name,
                    email = email,
                    provider = "email"
                )
            )

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------- LOGIN COM EMAIL/SENHA ----------
    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.failure(Exception("Falha no login"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------- LOGIN COM GOOGLE (método alternativo) ----------
    suspend fun signInWithGoogle(credential: AuthCredential): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: return Result.failure(Exception("Falha no login Google"))

            // Salva apenas se for novo usuário
            if (result.additionalUserInfo?.isNewUser == true) {
                saveUserToFirestore(
                    User(
                        uid = user.uid,
                        name = user.displayName ?: "",
                        email = user.email ?: "",
                        photoUrl = user.photoUrl?.toString() ?: "",
                        provider = "google"
                    )
                )
            }

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------- REDEFINIR SENHA POR EMAIL ----------
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------- REENVIAR EMAIL DE VERIFICAÇÃO ----------
    suspend fun resendVerificationEmail(): Result<Unit> {
        return try {
            currentUser?.sendEmailVerification()?.await()
                ?: return Result.failure(Exception("Nenhum usuário logado"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------- LOGOUT ----------
    fun logout() {
        auth.signOut()
    }

    // ---------- SALVAR/ATUALIZAR DADOS NO FIRESTORE ----------
    private suspend fun saveUserToFirestore(user: User) {
        firestore.collection("users")
            .document(user.uid)
            .set(user)
            .await()
    }

    // ---------- BUSCAR DADOS DO USUÁRIO ----------
    suspend fun getUserData(uid: String): Result<User> {
        return try {
            val snapshot = firestore.collection("users").document(uid).get().await()
            val user = snapshot.toObject(User::class.java)
                ?: return Result.failure(Exception("Usuário não encontrado"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
