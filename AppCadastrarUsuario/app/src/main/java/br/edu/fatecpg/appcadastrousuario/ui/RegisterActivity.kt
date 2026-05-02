package br.edu.fatecpg.appcadastrousuario.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.edu.fatecpg.appcadastrousuario.databinding.ActivityRegisterBinding
import br.edu.fatecpg.appcadastrousuario.utils.AuthRepository
import br.edu.fatecpg.appcadastrousuario.utils.FirebaseErrorTranslator
import br.edu.fatecpg.appcadastrousuario.utils.Validator
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authRepo = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { performRegister() }
        binding.tvLogin.setOnClickListener { finish() }
    }

    private fun performRegister() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirm = binding.etConfirmPassword.text.toString()

        binding.tilName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        if (!Validator.isValidName(name)) {
            binding.tilName.error = "Nome deve ter ao menos 3 caracteres"
            return
        }
        if (!Validator.isValidEmail(email)) {
            binding.tilEmail.error = "Email inválido"
            return
        }
        if (!Validator.isValidPassword(password)) {
            binding.tilPassword.error = "Mínimo 6 caracteres com letras e números"
            return
        }
        if (!Validator.passwordsMatch(password, confirm)) {
            binding.tilConfirmPassword.error = "As senhas não coincidem"
            return
        }
        if (!binding.cbTerms.isChecked) {
            showToast("Você precisa aceitar os termos de uso")
            return
        }

        showLoading(true)
        lifecycleScope.launch {
            val result = authRepo.register(name, email, password)
            showLoading(false)
            result.onSuccess {
                showToast("Cadastro realizado! Verifique seu email.")
                authRepo.logout()
                finish()
            }.onFailure { e ->
                showToast(FirebaseErrorTranslator.translate(e))
            }
        }
    }

    private fun showLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !loading
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}
