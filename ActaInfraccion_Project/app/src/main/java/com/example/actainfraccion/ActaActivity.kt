package com.example.actainfraccion

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

class ActaActivity : AppCompatActivity() {
    lateinit var etNombre: EditText
    lateinit var etDni: EditText
    lateinit var etEmpresa: EditText
    lateinit var etCiudad: EditText
    lateinit var etDomicilio: EditText
    lateinit var etTelefono: EditText
    lateinit var etEmail: EditText
    lateinit var signaturePad: SignaturePadView
    lateinit var btnSelectInspector: Button
    lateinit var btnGuardar: Button
    lateinit var btnGenerarPdf: Button
    lateinit var btnEnviarMail: Button
    lateinit var btnImprimir: Button
    val REQUEST_SELECT_INSPECTOR = 100
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_acta)
        etNombre = findViewById(R.id.etNombre)
        etDni = findViewById(R.id.etDni)
        etEmpresa = findViewById(R.id.etEmpresa)
        etCiudad = findViewById(R.id.etCiudad)
        etDomicilio = findViewById(R.id.etDomicilio)
        etTelefono = findViewById(R.id.etTelefono)
        etEmail = findViewById(R.id.etEmail)
        signaturePad = findViewById(R.id.signaturePad)
        btnSelectInspector = findViewById(R.id.btnSelectInspector)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnGenerarPdf = findViewById(R.id.btnGenerarPdf)
        btnEnviarMail = findViewById(R.id.btnEnviarMail)
        btnImprimir = findViewById(R.id.btnImprimir)
        btnSelectInspector.setOnClickListener {
            val i = Intent(this, InspectorSelectionActivity::class.java)
            startActivityForResult(i, REQUEST_SELECT_INSPECTOR)
        }
        btnGuardar.setOnClickListener { saveLocally() }
        btnGenerarPdf.setOnClickListener { generatePdf() }
        btnEnviarMail.setOnClickListener { sendByEmail() }
        btnImprimir.setOnClickListener { printViaBluetooth() }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SELECT_INSPECTOR && resultCode == Activity.RESULT_OK) {
            val name = data?.getStringExtra("inspector_name")
            val dni = data?.getStringExtra("inspector_dni")
            findViewById<EditText>(R.id.etInspectorName).setText(name)
            findViewById<EditText>(R.id.etInspectorDni).setText(dni)
            val sigUri = data?.getStringExtra("inspector_signature_uri")
            if (!sigUri.isNullOrEmpty()) {
                val iv = findViewById<ImageView>(R.id.ivInspectorSignature)
                iv.setImageURI(Uri.parse(sigUri))
            }
        }
    }
    private fun saveLocally() {
        Toast.makeText(this, "Guardado localmente (ejemplo)", Toast.LENGTH_SHORT).show()
    }
    private fun generatePdf() {
        val view = findViewById<android.view.View>(R.id.scrollRoot)
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.draw(canvas)
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
        val page = doc.startPage(pageInfo)
        page.canvas.drawBitmap(bitmap, 0f, 0f, null)
        doc.finishPage(page)
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val fileName = "Acta_${sdf.format(Date())}.pdf"
        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
        try {
            val out: OutputStream = FileOutputStream(file)
            doc.writeTo(out)
            out.close()
            Toast.makeText(this, "PDF generado: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error al generar PDF: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            doc.close()
        }
    }
    private fun sendByEmail() {
        val pdfFile = findLatestPdf() ?: run {
            Toast.makeText(this, "No hay PDF para enviar", Toast.LENGTH_SHORT).show(); return
        }
        val uri = androidx.core.content.FileProvider.getUriForFile(this, "${packageName}.fileprovider", pdfFile)
        val emailIntent = Intent(Intent.ACTION_SEND)
        emailIntent.type = "application/pdf"
        emailIntent.putExtra(Intent.EXTRA_EMAIL, arrayOf("pescacontinentaltdf@gmail.com"))
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Acta de Infracción")
        emailIntent.putExtra(Intent.EXTRA_STREAM, uri)
        emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(Intent.createChooser(emailIntent, "Enviar email"))
    }
    private fun findLatestPdf(): File? {
        val docs = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: return null
        val files = docs.listFiles { f -> f.extension.equals("pdf", true) }
        if (files == null || files.isEmpty()) return null
        return files.maxByOrNull { it.lastModified() }
    }
    private fun printViaBluetooth() {
        Toast.makeText(this, "Abrir conexión Bluetooth (implementación necesaria)", Toast.LENGTH_SHORT).show()
    }
}
