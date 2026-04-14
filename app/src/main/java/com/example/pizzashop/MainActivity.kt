package com.example.pizzashop

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.pizzashop.utils.AuthManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val authManager = AuthManager(this)
        val navController = findNavController(R.id.nav_host_fragment)

        // Если пользователь не залогинен, показываем LoginFragment
        if (authManager.getLoggedInUser() == null) {
            navController.navigate(R.id.loginFragment)
        }

        val navView: BottomNavigationView = findViewById(R.id.nav_view)
        setupActionBarWithNavController(navController)
        navView.setupWithNavController(navController)
    }
}