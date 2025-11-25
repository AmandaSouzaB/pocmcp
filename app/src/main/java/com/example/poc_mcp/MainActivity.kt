package com.example.poc_mcp

import android.content.Intent
import android.widget.Toast
import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.poc_mcp.ui.theme.PocmcpTheme

import android.util.Log
import com.example.poc_mcp.utils.EventTracker

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Log.d(TAG, "MainActivity criada")

        // Configurar botões
        setupTestButton()
        setupCampaignsButton()
        setupContentZonesButton()
    }

    override fun onStart() {
        super.onStart()

        Log.d(TAG, "========================================")
        Log.d(TAG, "MainActivity iniciada")
        Log.d(TAG, "========================================")

        // Atributos do usuário
        val userAttributes = mapOf(
            "nome" to "João Silva",
            "cpf" to "123.456.789-00",
            "emailAddress" to "joao.silva@example.com",
            "telefone" to "(11) 98765-4321",
            "segmento" to "Premium",
            "dataCadastro" to "2024-01-15"
        )

        // EVENTO 1: App foi aberto com atributos do usuário
        EventTracker.sendAppOpenedEvent(this, userAttributes)

        // EVENTO 2: Tela foi visualizada com atributos do usuário
        EventTracker.sendScreenViewEvent(this, "Home", userAttributes)
    }

    /**
     * Configura botão de teste para enviar evento de clique
     */
    private fun setupTestButton() {
        val button = findViewById<Button>(R.id.btnTest)

        button?.setOnClickListener {
            Log.d(TAG, "Botão clicado!")

            // EVENTO 3: Botão foi clicado
            EventTracker.sendButtonClickEvent(this, "TestButton")

            Toast.makeText(this, "Evento de clique enviado!", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Configura botão para navegar para tela de campanhas
     */
    private fun setupCampaignsButton() {
        val button = findViewById<Button>(R.id.btnCampaigns)

        button?.setOnClickListener {
            Log.d(TAG, "Navegando para tela de campanhas")

            // Rastreia a navegação
            EventTracker.sendButtonClickEvent(this, "ViewCampaigns")

            // Abre a CampaignActivity
            val intent = Intent(this, CampaignActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Configura botão para navegar para tela de Content Zones
     */
    private fun setupContentZonesButton() {
        val button = findViewById<Button>(R.id.btnContentZones)

        button?.setOnClickListener {
            Log.d(TAG, "Navegando para tela de Content Zones")

            // Rastreia a navegação
            EventTracker.sendButtonClickEvent(this, "ViewContentZones")

            // Abre a ContentZoneActivity
            val intent = Intent(this, ContentZoneActivity::class.java)
            startActivity(intent)
        }
    }
}