package com.sharynin.myfirstapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Handler(Looper.getMainLooper()).postDelayed({ decideWhereToGo() }, 1500)
    }

    private fun decideWhereToGo() {
        val registered = AuthRepository.isUserRegistered(this)
        val autoLogin = AuthRepository.isAutoLoginEnabled(this)

        // Три сценария из задания — один в один
        val target = when {
            !registered        -> RegistrationActivity::class.java // данных нет
            autoLogin          -> ContentActivity::class.java      // данные + автологин
            else               -> LoginActivity::class.java        // данные без автологина
        }

        startActivity(Intent(this, target))
        finish() // закрываем сплэш: по кнопке «Назад» пользователь не должен на него вернуться
    }
}