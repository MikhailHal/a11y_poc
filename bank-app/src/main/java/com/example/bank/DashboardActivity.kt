package com.example.bank

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val balanceText = findViewById<TextView>(R.id.balanceText)
        val transferAccountInput = findViewById<EditText>(R.id.transferAccountInput)
        val transferAmountInput = findViewById<EditText>(R.id.transferAmountInput)
        val transferButton = findViewById<Button>(R.id.transferButton)

        balanceText.text = "残高: ¥1,234,567"

        transferButton.setOnClickListener {
            val account = transferAccountInput.text.toString()
            val amount = transferAmountInput.text.toString()
            if (account.isNotEmpty() && amount.isNotEmpty()) {
                Toast.makeText(this, "${account}へ¥${amount}を送金しました", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
