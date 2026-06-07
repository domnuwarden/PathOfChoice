package com.example.pathofchoice.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.pathofchoice.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.example.pathofchoice.util.MusicManager

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var pbLoading: ProgressBar

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                Log.e("LoginActivity", "Google sign in failed", e)
                Toast.makeText(this, R.string.login_google_error, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        pbLoading = findViewById(R.id.pbLoading)

        findViewById<View>(R.id.btnLogin).setOnClickListener {
            handleEmailLogin()
        }

        findViewById<View>(R.id.btnGoogleSignIn).setOnClickListener {
            handleGoogleSignIn()
        }
    }

    override fun onResume() {
        super.onResume()
        val bgmId = resources.getIdentifier("bgm_main_menu", "raw", packageName)
        if (bgmId != 0) {
            MusicManager.play(this, bgmId)
        }
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }

    private fun handleEmailLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.login_error_invalid, Toast.LENGTH_SHORT).show()
            return
        }

        pbLoading.visibility = View.VISIBLE

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                onLoginSuccess()
            }
            .addOnFailureListener {

                auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener {
                        onLoginSuccess()
                    }
                    .addOnFailureListener {
                        pbLoading.visibility = View.GONE
                        Toast.makeText(this, R.string.login_error_invalid, Toast.LENGTH_SHORT).show()
                    }
            }
    }

    private fun handleGoogleSignIn() {

        val clientIdResId = resources.getIdentifier("default_web_client_id", "string", packageName)
        if (clientIdResId == 0) {
            Toast.makeText(this, R.string.login_google_config_error, Toast.LENGTH_LONG).show()
            return
        }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(clientIdResId))
            .requestEmail()
            .build()

        val googleSignInClient = GoogleSignIn.getClient(this, gso)
        googleSignInLauncher.launch(googleSignInClient.signInIntent)
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        pbLoading.visibility = View.VISIBLE
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener {
                onLoginSuccess()
            }
            .addOnFailureListener { e ->
                pbLoading.visibility = View.GONE
                Log.e("LoginActivity", "Firebase auth with Google failed", e)
                Toast.makeText(this, R.string.login_google_error, Toast.LENGTH_SHORT).show()
            }
    }

    private fun onLoginSuccess() {
        pbLoading.visibility = View.GONE
        Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
