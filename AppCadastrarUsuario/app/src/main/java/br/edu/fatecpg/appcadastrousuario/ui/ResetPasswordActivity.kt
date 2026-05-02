package br.edu.fatecpg.appcadastrousuario.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.edu.fatecpg.appcadastrousuario.databinding.ActivityResetPasswordBinding
import br.edu.fatecpg.appcadastrousuario.utils.AuthRepository
import br.edu.fatecpg.appcadastrousuario.utils.FirebaseErrorTranslator
import br.edu.fatecpg.appcadastrousuario.utils.Validator
import kotlinx.coroutines.launch

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResetPasswordBinding
    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSendReset.setOnClickListener { sendResetEmail() }
    }

    private fun sendResetEmail() {
        val email = binding.etEmail.text.toString().trim()
        binding.tilEmail.error = null

        if (!Validator.isValidEmail(email)) {
            binding.tilEmail.error = "Email inválido"
            return
        }

        showLoading(true)
        lifecycleScope.launch {
            val result = authRepo.sendPasswordResetEmail(email)
            showLoading(false)
            result.onSuccess {
                Toast.makeText(
                    this@ResetPasswordActivity,
                    "Email de redefinição enviado para $email",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }.onFailure { e ->
                Toast.makeText(
                    this@ResetPasswordActivity,
                    FirebaseErrorTranslator.translate(e),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnSendReset.isEnabled = !loading
    }
}
