package com.duakhan.foodstore

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.duakhan.foodstore.ui.menu.MenuActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var storing: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val goToLogin = findViewById<TextView>(R.id.GoToLogin)
        goToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        auth = FirebaseAuth.getInstance()
        storing = FirebaseFirestore.getInstance()

        val Name_SignUp = findViewById<EditText>(R.id.Name_SignUp)
        val etEmailAddress_SignUp = findViewById<EditText>(R.id.etEmailAddress_SignUp)
        val etPassword_SignUp = findViewById<EditText>(R.id.etPassword_SignUp)
        val etCPassword_SignUp = findViewById<EditText>(R.id.etCPassword_SignUp)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)

        btnSignUp.setOnClickListener {
            val userName = Name_SignUp.text.toString().trim()
            val emailAddress = etEmailAddress_SignUp.text.toString().trim()
            val password = etPassword_SignUp.text.toString().trim()
            val confirmPassword = etCPassword_SignUp.text.toString().trim()

            if (userName.isEmpty()) {
                Name_SignUp.error = "Name is required"
                return@setOnClickListener
            }

            if (emailAddress.isEmpty()) {
                etEmailAddress_SignUp.error = "Email is required"
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(emailAddress).matches()) {
                etEmailAddress_SignUp.error = "Enter a valid email"
                return@setOnClickListener
            }

            if (password.length < 8) {
                etPassword_SignUp.error = "Password must be atleast 8 characters long"
                return@setOnClickListener
            }
            if (confirmPassword.isEmpty()) {
                etCPassword_SignUp.error = "Please confirm your password"
                return@setOnClickListener
            }
            if (confirmPassword != password) {
                etCPassword_SignUp.error = "Password does not match"
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(emailAddress, password)
                .addOnCompleteListener(this) { result ->
                    if (result.isSuccessful) {
                        val uid = auth.currentUser!!.uid

                        val userData = hashMapOf(
                            "Name_SignUp" to userName,
                            "etEmailAddress_SignUp" to emailAddress
                        )
                        storing.collection("users")
                            .document(uid)
                            .set(userData)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    this,
                                    "Account created Successfully!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                startActivity(Intent(this, MenuActivity::class.java))
                                finish()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    this,
                                    "Data Storage failed: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    } else {
                        Toast.makeText(
                            this,
                            "Signup Failed: ${result.exception?.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}