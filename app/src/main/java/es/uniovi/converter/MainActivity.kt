package es.uniovi.converter

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    lateinit var editTextEuros: EditText
    lateinit var editTextDollars: EditText
    lateinit var textViewRateInfo: TextView

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editTextEuros = findViewById(R.id.editTextEuros)
        editTextDollars = findViewById(R.id.editTextDollars)
        textViewRateInfo = findViewById(R.id.textViewRateInfo)

        viewModel.exchangeRateInfo.observe(this) { info ->
            textViewRateInfo.text = "1 EUR = ${info.rate} USD (Fecha: ${info.date})"
        }

        viewModel.fetchExchangeRate()
    }

    fun onClickToDollars(view: View) {
        Toast.makeText(this, "Convirtiendo a dólares...", Toast.LENGTH_SHORT).show()
        val factor = viewModel.exchangeRateInfo.value?.rate ?: 1.16
        convert(editTextEuros, editTextDollars, factor)
    }

    fun onClickToEuros(view: View) {
        Toast.makeText(this, "Convirtiendo a euros...", Toast.LENGTH_SHORT).show()
        val rate = viewModel.exchangeRateInfo.value?.rate ?: 1.16
        convert(editTextDollars, editTextEuros, 1.0 / rate)
    }

    private fun convert(source: EditText, destination: EditText, factor: Double) {
        val text = source.text.toString()
        val value = text.toDoubleOrNull()
        if (value == null) {
            destination.setText("")
            return
        }
        destination.setText((value * factor).toString())
    }
}