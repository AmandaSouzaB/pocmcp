package com.example.poc_mcp

import android.app.Application
import android.util.Log
import com.evergage.android.Evergage
import com.example.poc_mcp.PersonalizationApp
/**
 * Classe Application customizada para inicializar o Evergage SDK
 * Esta classe é instanciada ANTES de qualquer Activity
 */
class PersonalizationApp : Application() {

    companion object {
        private const val TAG = "PersonalizationApp"
    }

    override fun onCreate() {
        super.onCreate()

        Log.d(TAG, "========================================")
        Log.d(TAG, "Inicializando aplicação...")
        Log.d(TAG, "========================================")

        // Inicializa o Evergage SDK
        initializeEvergage()
    }

    /**
     * Inicializa o SDK do Salesforce Marketing Cloud Personalization
     */
    private fun initializeEvergage() {
        try {
            Log.d(TAG, " Iniciando Evergage SDK...")

            // ====== PASSO 1: Inicializa o SDK com o contexto ======
            Evergage.initialize(this)
            Log.d(TAG, " SDK inicializado")

            // ====== PASSO 2: Inicia com suas credenciais ======
            Evergage.getInstance().start(
                PersonalizationConfig.ACCOUNT_KEY,
                PersonalizationConfig.DATASET
            )
            Log.d(TAG, " SDK conectado ao Salesforce")

            // ====== PASSO 3: Define User ID ======
            val userId = generateUserId()
            Evergage.getInstance().setUserId(userId)
            Log.d(TAG, " User ID definido: $userId")

            // ====== PASSO 4: (Opcional) Adiciona atributos do usuário ======
            setUserAttributes()

            Log.d(TAG, "========================================")
            Log.d(TAG, " Evergage SDK inicializado com sucesso!")
            Log.d(TAG, "Account: ${PersonalizationConfig.ACCOUNT_KEY}")
            Log.d(TAG, "Dataset: ${PersonalizationConfig.DATASET}")
            Log.d(TAG, "User ID: $userId")
            Log.d(TAG, "========================================")

        } catch (e: Exception) {
            Log.e(TAG, "========================================")
            Log.e(TAG, " ERRO ao inicializar Evergage SDK")
            Log.e(TAG, "Mensagem: ${e.message}")
            Log.e(TAG, "========================================")
            e.printStackTrace()
        }
    }

    /**
     * Gera ou recupera o ID do usuário
     * Em produção, use o ID do seu sistema de autenticação
     */
    private fun generateUserId(): String {
        // OPÇÃO 1: Para usuários autenticados (RECOMENDADO em produção)
        // return AuthManager.getCurrentUserId()

        // OPÇÃO 2: Para testes - ID único baseado no timestamp
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        var userId = prefs.getString("user_id", null)

        if (userId == null) {
            userId = "user_android_${System.currentTimeMillis()}"
            prefs.edit().putString("user_id", userId).apply()
            Log.d(TAG, "Novo usuário criado: $userId")
        } else {
            Log.d(TAG, "Usuário existente: $userId")
        }

        return userId
    }

    /**
     * Define atributos personalizados do usuário
     * Use isso para segmentar campanhas no Salesforce
     */
    private fun setUserAttributes() {
        try {
            // Exemplos de atributos que você pode definir:
            // Evergage.getInstance().setUserAttribute("plano", "premium")
            // Evergage.getInstance().setUserAttribute("idade", 28)
            // Evergage.getInstance().setUserAttribute("cidade", "São Paulo")
            // Evergage.getInstance().setUserAttribute("interesses", "tecnologia,games")

            Log.d(TAG, " Atributos do usuário configurados")
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao definir atributos: ${e.message}")
        }
    }
}