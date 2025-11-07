package com.example.actainfraccion
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
class InspectorSelectionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inspector_selection)
        val rv = findViewById<RecyclerView>(R.id.rvInspectors)
        rv.layoutManager = LinearLayoutManager(this)
        val inspectors = listOf(Inspector("Juan Perez","23456789", null), Inspector("María López","12345678", null))
        val adapter = InspectorAdapter(inspectors) { inspector ->
            val i = Intent()
            i.putExtra("inspector_name", inspector.name)
            i.putExtra("inspector_dni", inspector.dni)
            setResult(Activity.RESULT_OK, i)
            finish()
        }
        rv.adapter = adapter
    }
}
data class Inspector(val name: String, val dni: String, val signatureUri: String?)
