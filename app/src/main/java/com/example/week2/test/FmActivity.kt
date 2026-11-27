package com.example.week2.test

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class FmActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            val list = ListFragment()
            supportFragmentManager.beginTransaction()
                .add(android.R.id.content, list, "ListFragment")
                .commit()
        }
    }
}