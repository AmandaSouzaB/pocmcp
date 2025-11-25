package com.example.poc_mcp.utils

import android.app.Activity
import android.util.Log
import com.evergage.android.Evergage

/**
 * Helper class para rastrear eventos no Salesforce Marketing Cloud Personalization
 */
object EventTracker {

    private const val TAG = "EventTracker"

    /**
     * Envia um evento genérico
     */
    fun sendEvent(activity: Activity, eventName: String) {
        sendEvent(activity, eventName, null)
    }

    fun sendEvent(activity: Activity, eventName: String, attributes: Map<String, Any?>?) {
        try {
            Log.d(TAG, "Enviando evento: $eventName")

            if (attributes != null && attributes.isNotEmpty()) {
                Log.d(TAG, "Atributos do usuário:")
                attributes.forEach { (key, value) ->
                    Log.d(TAG, "      $key: $value")
                }
            }

            val screen = Evergage.getInstance().getScreenForActivity(activity)

            if (screen == null) {
                Log.e(TAG, "Screen é null! Evento NÃO enviado: $eventName")
                return
            }

            // Define atributos do usuário ANTES de enviar o evento
            if (attributes != null && attributes.isNotEmpty()) {
                setUserAttributes(activity, attributes)
            }

            // Envia o evento (atributos já estão associados ao usuário)
            screen.trackAction(eventName)

            Log.d(TAG, "Evento enviado: $eventName")

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao enviar evento '$eventName': ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * Este método apenas:
     * 1. Identifica o usuário (setUserId)
     * 2. Loga os atributos para debug/validação
     */
    fun setUserAttributes(activity: Activity, attributes: Map<String, Any?>) {
        try {
            Log.d(TAG, "")
            Log.d(TAG, "════════════════════════════════════════")
            Log.d(TAG, "IDENTIFICAÇÃO DE USUÁRIO")
            Log.d(TAG, "════════════════════════════════════════")

            val evergageInstance = Evergage.getInstance()

            // 1. Extrai o userId dos atributos
            val userId = attributes["cpf"] as? String
                ?: attributes["emailAddress"] as? String
                ?: attributes["email"] as? String
                ?: attributes["userId"] as? String

            if (userId != null) {
                // Identifica o usuário no MCP
                evergageInstance.setUserId(userId)
                Log.d(TAG, "Usuário identificado: $userId")
                Log.d(TAG, " Todos os eventos futuros serão associados a este ID")
            } else {
                Log.w(TAG, "AVISO: Nenhum userId encontrado!")
                Log.w(TAG, "   Eventos serão anônimos")
                return
            }

            // 2. Loga todos os atributos (apenas para debug/validação)
            Log.d(TAG, "")
            Log.d(TAG, "Atributos recebidos do app (${attributes.size}):")
            attributes.forEach { (key, value) ->
                val cleanKey = key.trim()
                val cleanValue = value?.toString()?.trim()
                if (cleanValue != null) {
                    Log.d(TAG, "   • $cleanKey = $cleanValue")
                }
            }


        } catch (e: Exception) {
            Log.e(TAG, "Erro ao definir atributos do usuário: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * Evento: App foi aberto
     */
    fun sendAppOpenedEvent(activity: Activity) {
        sendEvent(activity, "AppOpened")
    }

    /**
     * Evento: Botão foi clicado
     */
    fun sendButtonClickEvent(activity: Activity, buttonName: String) {
        sendEvent(activity, "ButtonClicked_$buttonName")
    }

    /**
     * Evento: Tela foi visualizada
     */
    fun sendScreenViewEvent(activity: Activity, screenName: String) {
        sendEvent(activity, "ScreenView_$screenName")
    }

    /**
     * Evento: Tela foi visualizada com atributos de usuário
     */
    fun sendScreenViewEvent(activity: Activity, screenName: String, attributes: Map<String, Any?>) {
        sendEvent(activity, "ScreenView_$screenName", attributes)
    }

    /**
     * Evento: App foi aberto com atributos de usuário
     */
    fun sendAppOpenedEvent(activity: Activity, attributes: Map<String, Any?>) {
        sendEvent(activity, "AppOpened", attributes)
    }
}