package com.example.actainfraccion

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<MaterialButton>(R.id.btn_new_acta).setOnClickListener {
            startActivity(Intent(this, ActaActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btn_inspectores).setOnClickListener {
            startActivity(Intent(this, InspectorSelectionActivity::class.java))
        }
    }
}
