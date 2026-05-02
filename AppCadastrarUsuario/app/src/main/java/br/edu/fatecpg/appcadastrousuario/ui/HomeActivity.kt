package br.edu.fatecpg.appcadastrousuario.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.edu.fatecpg.appcadastrousuario.R
import br.edu.fatecpg.appcadastrousuario.databinding.ActivityHomeBinding
import br.edu.fatecpg.appcadastrousuario.utils.AuthRepository
import br.edu.fatecpg.appcadastrousuario.utils.FirebaseErrorTranslator
import com.bumptech.glide.Glide
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserInfo()
        setupListeners()
    }

    private fun loadUserInfo() {
        val user = authRepo.currentUser ?: run {
            redirectToLogin()
            return
        }

        binding.tvName.text = user.displayName ?: "Usuário"
        binding.tvEmail.text = user.email ?: "-"
        binding.tvProvider.text = if (user.providerData.any { it.providerId == "google.com" }) {
            "Logado via: Google"
        } else {
            "Logado via: Email/Senha"
        }

        if (user.isEmailVerified) {
            binding.tvVerified.text = "✓ Email verificado"
            binding.tvVerified.setTextColor(getColor(R.color.success_green))
            binding.btnResendVerification.visibility = View.GONE
        } else {
            binding.tvVerified.text = "⚠ Email não verificado"
            binding.tvVerified.setTextColor(getColor(R.color.warning_orange))
            binding.btnResendVerification.visibility = View.VISIBLE
        }

        user.photoUrl?.let {
            Glide.with(this)
                .load(it)
                .placeholder(R.drawable.ic_person)
                .circleCrop()
                .into(binding.ivProfile)
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener { confirmLogout() }
        binding.btnResendVerification.setOnClickListener { resendVerification() }
    }

    private fun resendVerification() {
        lifecycleScope.launch {
            val result = authRepo.resendVerificationEmail()
            result.onSuccess {
                Toast.makeText(
                    this@HomeActivity,
                    "Email de verificação reenviado!",
                    Toast.LENGTH_LONG
                ).show()
            }.onFailure { e ->
                Toast.makeText(
                    this@HomeActivity,
                    FirebaseErrorTranslator.translate(e),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Sair")
            .setMessage("Deseja realmente encerrar a sessão?")
            .setPositiveButton("Sim") { _, _ -> performLogout() }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun performLogout() {
        authRepo.logout()
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        GoogleSignIn.getClient(this, gso).signOut()
        redirectToLogin()
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
