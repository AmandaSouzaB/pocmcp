package com.example.poc_mcp

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.evergage.android.Campaign
import com.evergage.android.CampaignHandler
import com.evergage.android.Evergage
import com.example.poc_mcp.utils.EventTracker

/**
 * Activity que demonstra o uso de CampaignHandler
 * Recebe e exibe campanhas dinâmicas do Salesforce Marketing Cloud
 */
class CampaignActivity : Activity() {

    companion object {
        private const val TAG = "CampaignActivity"
        // Nome do Campaign Target (deve ser EXATAMENTE igual ao configurado no MCP)
        private const val CAMPAIGN_TARGET = "Banner Promocional"
    }

    // Referências dos elementos da UI
    private lateinit var campaignContainer: View
    private lateinit var txtCampaignTitle: TextView
    private lateinit var txtCampaignMessage: TextView
    private lateinit var txtCampaignDiscount: TextView
    private lateinit var btnCampaignAction: Button
    private lateinit var btnCloseCampaign: ImageView
    private lateinit var emptyState: View

    // Armazena a campanha atual para evitar duplicatas
    private var currentCampaign: Campaign? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_campaign)

        Log.d(TAG, "========================================")
        Log.d(TAG, "CampaignActivity criada")
        Log.d(TAG, "========================================")

        // Inicializar views
        initViews()

        // Configurar listeners
        setupListeners()
    }

    /**
     * Inicializa as referências das views
     */
    private fun initViews() {
        campaignContainer = findViewById(R.id.campaignContainer)
        txtCampaignTitle = findViewById(R.id.txtCampaignTitle)
        txtCampaignMessage = findViewById(R.id.txtCampaignMessage)
        txtCampaignDiscount = findViewById(R.id.txtCampaignDiscount)
        btnCampaignAction = findViewById(R.id.btnCampaignAction)
        btnCloseCampaign = findViewById(R.id.btnCloseCampaign)
        emptyState = findViewById(R.id.emptyState)

        // Inicialmente mostra o estado vazio
        showEmptyState()
    }

    /**
     * Configura os listeners dos botões
     */
    private fun setupListeners() {
        // Botão de ação da campanha (CTA)
        btnCampaignAction.setOnClickListener {
            Log.d(TAG, "Usuário clicou no CTA da campanha")

            // Rastreia o clique no botão
            EventTracker.sendButtonClickEvent(this, "CampaignCTA")

            Toast.makeText(
                this,
                "Ação da campanha executada!",
                Toast.LENGTH_SHORT
            ).show()

        }

        // Botão para fechar/dispensar a campanha
        btnCloseCampaign.setOnClickListener {
            Log.d(TAG, "Usuário fechou a campanha")

            // Rastreia o fechamento
            EventTracker.sendEvent(this, "CampaignDismissed")

            hideCampaign()
        }
    }

    override fun onStart() {
        super.onStart()

        Log.d(TAG, "========================================")
        Log.d(TAG, "CampaignActivity iniciada - Registrando handler")
        Log.d(TAG, "========================================")

        // Envia evento de visualização de tela
        // IMPORTANTE: Isso pode disparar campanhas no MCP
        EventTracker.sendScreenViewEvent(this, "Campaign")

        // Registra o CampaignHandler
        registerCampaignHandler()
    }

    /**
     * Registra o handler para receber campanhas do Salesforce
     * PASSO CRÍTICO: Este é o coração da funcionalidade!
     */
    private fun registerCampaignHandler() {
        try {
            // Obtém o screen do Evergage para esta Activity
            val screen = Evergage.getInstance().getScreenForActivity(this)

            if (screen == null) {
                Log.e(TAG, "Screen é null! Não foi possível registrar o handler")
                return
            }

            // Registra o handler com o Campaign Target
            screen.setCampaignHandler(object : CampaignHandler {
                override fun handleCampaign(campaign: Campaign) {
                    Log.d(TAG, "====================================")
                    Log.d(TAG, "CAMPANHA RECEBIDA!")
                    Log.d(TAG, "====================================")

                    // IMPORTANTE: Verificar se é a mesma campanha para evitar re-renderização
                    if (campaign == currentCampaign) {
                        Log.d(TAG, "Campanha duplicada - ignorando")
                        return
                    }

                    // Processar a campanha
                    processCampaign(campaign)
                }
            }, CAMPAIGN_TARGET)

            Log.d(TAG, "CampaignHandler registrado para: $CAMPAIGN_TARGET")

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao registrar CampaignHandler: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * Processa e exibe os dados da campanha recebida
     * VALIDAÇÃO: Sempre valide os dados pois campanhas podem mudar no MCP!
     */
    private fun processCampaign(campaign: Campaign) {
        try {
            // Armazena a campanha atual
            currentCampaign = campaign

            Log.d(TAG, "Processando dados da campanha...")

            // Extrai os dados da campanha (definidos no MCP)
            val data = campaign.data

            if (data == null) {
                Log.e(TAG, "Campanha sem dados!")
                return
            }

            // Extrair campos (use os mesmos nomes definidos no MCP)
            val title = data.optString("titulo", "Promoção Especial!")
            val message = data.optString("mensagem", "")
            val discount = data.optString("desconto", "")
            val ctaText = data.optString("textoBotao", "Ver Oferta")

            Log.d(TAG, "Dados extraídos:")
            Log.d(TAG, "Título: $title")
            Log.d(TAG, "Mensagem: $message")
            Log.d(TAG, "Desconto: $discount")
            Log.d(TAG, "CTA: $ctaText")

            // Atualizar UI na thread principal
            runOnUiThread {
                displayCampaign(title, message, discount, ctaText)
            }

            Log.d(TAG, "Campanha exibida com sucesso!")

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao processar campanha: ${e.message}")
            e.printStackTrace()

            runOnUiThread {
                Toast.makeText(
                    this,
                    "Erro ao carregar campanha",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    /**
     * Atualiza a UI com os dados da campanha
     */
    private fun displayCampaign(title: String, message: String, discount: String, ctaText: String) {
        // Preencher textos
        txtCampaignTitle.text = title
        txtCampaignMessage.text = message

        // Mostrar desconto apenas se houver
        if (discount.isNotEmpty()) {
            txtCampaignDiscount.text = discount
            txtCampaignDiscount.visibility = View.VISIBLE
        } else {
            txtCampaignDiscount.visibility = View.GONE
        }

        btnCampaignAction.text = ctaText

        // Mostrar o container da campanha
        emptyState.visibility = View.GONE
        campaignContainer.visibility = View.VISIBLE

        Toast.makeText(
            this,
            "Nova campanha recebida!",
            Toast.LENGTH_SHORT
        ).show()
    }

    /**
     * Esconde a campanha e mostra o estado vazio
     */
    private fun hideCampaign() {
        campaignContainer.visibility = View.GONE
        emptyState.visibility = View.VISIBLE
        currentCampaign = null
    }

    /**
     * Mostra o estado vazio (nenhuma campanha)
     */
    private fun showEmptyState() {
        campaignContainer.visibility = View.GONE
        emptyState.visibility = View.VISIBLE
    }

    override fun onStop() {
        super.onStop()

        Log.d(TAG, "========================================")
        Log.d(TAG, "CampaignActivity pausada - Removendo handler")
        Log.d(TAG, "========================================")

        // IMPORTANTE: Remover o handler quando a Activity não estiver visível
        removeCampaignHandler()
    }

    /**
     * Remove o CampaignHandler
     * IMPORTANTE: Sempre faça cleanup para evitar memory leaks!
     */
    private fun removeCampaignHandler() {
        try {
            val screen = Evergage.getInstance().getScreenForActivity(this)

            // Remove o handler passando null
            screen?.setCampaignHandler(null, CAMPAIGN_TARGET)

            Log.d(TAG, "✅ CampaignHandler removido")

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao remover CampaignHandler: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "CampaignActivity destruída")
    }
}
