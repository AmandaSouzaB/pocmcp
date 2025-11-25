package com.example.poc_mcp

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.evergage.android.Campaign
import com.evergage.android.CampaignHandler
import com.evergage.android.Evergage
import com.example.poc_mcp.utils.EventTracker

/**
 * Activity que demonstra múltiplos CampaignHandlers (simulando Content Zones)
 *
 * NOTA IMPORTANTE: O Android SDK não tem Content Zones como o Web SDK.
 * Esta implementação usa múltiplos CampaignHandlers para simular o comportamento.
 *
 * Cada "zona" é um Campaign Target separado que responde a eventos específicos.
 */
class ContentZoneActivity : Activity() {

    companion object {
        private const val TAG = "ContentZoneActivity"
        // Campaign Targets (devem ser configurados no MCP como Data Campaigns)
        private const val TARGET_BANNER = "Content Zone - Banner"
        private const val TARGET_PRODUCTS = "Content Zone - Produtos"
    }

    // Campanhas atuais
    private var currentBannerCampaign: Campaign? = null
    private var currentProductsCampaign: Campaign? = null

    // Referências da UI - Banner Principal
    private lateinit var bannerContainer: View
    private lateinit var imgBanner: ImageView
    private lateinit var txtBannerTitle: TextView
    private lateinit var txtBannerMessage: TextView
    private lateinit var btnBannerAction: Button
    private lateinit var emptyBanner: View

    // Referências da UI - Produtos Recomendados
    private lateinit var productsContainer: View
    private lateinit var txtProduct1: TextView
    private lateinit var txtProduct2: TextView
    private lateinit var txtProduct3: TextView
    private lateinit var emptyProducts: View

    // Botões de ação
    private lateinit var btnRefreshBanner: Button
    private lateinit var btnRefreshProducts: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_content_zone)

        Log.d(TAG, "========================================")
        Log.d(TAG, "ContentZoneActivity criada")
        Log.d(TAG, "========================================")

        initViews()
        setupListeners()
    }

    private fun initViews() {
        // Banner Principal
        bannerContainer = findViewById(R.id.bannerContainer)
        imgBanner = findViewById(R.id.imgBanner)
        txtBannerTitle = findViewById(R.id.txtBannerTitle)
        txtBannerMessage = findViewById(R.id.txtBannerMessage)
        btnBannerAction = findViewById(R.id.btnBannerAction)
        emptyBanner = findViewById(R.id.emptyBanner)

        // Produtos Recomendados
        productsContainer = findViewById(R.id.productsContainer)
        txtProduct1 = findViewById(R.id.txtProduct1)
        txtProduct2 = findViewById(R.id.txtProduct2)
        txtProduct3 = findViewById(R.id.txtProduct3)
        emptyProducts = findViewById(R.id.emptyProducts)

        // Botões
        btnRefreshBanner = findViewById(R.id.btnRefreshBanner)
        btnRefreshProducts = findViewById(R.id.btnRefreshProducts)

        // Inicialmente mostrar estados vazios
        showEmptyBanner()
        showEmptyProducts()
    }

    private fun setupListeners() {
        btnRefreshBanner.setOnClickListener {
            Log.d(TAG, "Solicitando conteúdo do Banner Principal...")
            fetchBannerContent()
        }

        btnRefreshProducts.setOnClickListener {
            Log.d(TAG, "Solicitando produtos recomendados...")
            fetchProductsContent()
        }

        btnBannerAction.setOnClickListener {
            Log.d(TAG, "Usuário clicou no CTA do banner")
            EventTracker.sendButtonClickEvent(this, "ContentZoneBannerCTA")
            Toast.makeText(this, "Banner action!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStart() {
        super.onStart()

        Log.d(TAG, "========================================")
        Log.d(TAG, "ContentZoneActivity iniciada")
        Log.d(TAG, "========================================")

        // Registra handlers para as duas "zonas"
        registerBannerHandler()
        registerProductsHandler()

        // Envia evento de visualização para disparar as campanhas
        EventTracker.sendScreenViewEvent(this, "ContentZone")
    }

    override fun onStop() {
        super.onStop()

        // Remove os handlers
        removeBannerHandler()
        removeProductsHandler()

        Log.d(TAG, "ContentZoneActivity parada - handlers removidos")
    }

    /**
     * Registra handler para o Banner
     */
    private fun registerBannerHandler() {
        try {
            Log.d(TAG, "Registrando handler para: $TARGET_BANNER")

            val screen = Evergage.getInstance().getScreenForActivity(this)

            if (screen == null) {
                Log.e(TAG, "Screen é null!")
                return
            }

            screen.setCampaignHandler(object : CampaignHandler {
                override fun handleCampaign(campaign: Campaign) {
                    Log.d(TAG, "Campanha recebida para Banner")

                    // Evita processar a mesma campanha novamente
                    if (campaign == currentBannerCampaign) {
                        Log.d(TAG, "Campanha de banner duplicada - ignorando")
                        return
                    }

                    currentBannerCampaign = campaign
                    processBannerCampaign(campaign)
                }
            }, TARGET_BANNER)

            Log.d(TAG, "Handler de banner registrado")

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao registrar handler de banner: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * Registra handler para Produtos
     */
    private fun registerProductsHandler() {
        try {
            Log.d(TAG, "Registrando handler para: $TARGET_PRODUCTS")

            val screen = Evergage.getInstance().getScreenForActivity(this)

            if (screen == null) {
                Log.e(TAG, "Screen é null!")
                return
            }

            screen.setCampaignHandler(object : CampaignHandler {
                override fun handleCampaign(campaign: Campaign) {
                    Log.d(TAG, "Campanha recebida para Produtos")

                    if (campaign == currentProductsCampaign) {
                        Log.d(TAG, "Campanha de produtos duplicada - ignorando")
                        return
                    }

                    currentProductsCampaign = campaign
                    processProductsCampaign(campaign)
                }
            }, TARGET_PRODUCTS)

            Log.d(TAG, "Handler de produtos registrado")

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao registrar handler de produtos: ${e.message}")
            e.printStackTrace()
        }
    }

    /**
     * Remove handler de banner
     */
    private fun removeBannerHandler() {
        try {
            val screen = Evergage.getInstance().getScreenForActivity(this)
            screen?.setCampaignHandler(null, TARGET_BANNER)
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao remover handler de banner: ${e.message}")
        }
    }

    /**
     * Remove handler de produtos
     */
    private fun removeProductsHandler() {
        try {
            val screen = Evergage.getInstance().getScreenForActivity(this)
            screen?.setCampaignHandler(null, TARGET_PRODUCTS)
        } catch (e: Exception) {
            Log.e(TAG, "Erro ao remover handler de produtos: ${e.message}")
        }
    }

    /**
     * Força re-trigger das campanhas enviando evento novamente
     */
    private fun fetchBannerContent() {
        Log.d(TAG, "Forçando refresh do banner...")
        EventTracker.sendButtonClickEvent(this, "RefreshBanner")
    }

    /**
     * Força re-trigger das campanhas enviando evento novamente
     */
    private fun fetchProductsContent() {
        Log.d(TAG, "Forçando refresh dos produtos...")
        EventTracker.sendButtonClickEvent(this, "RefreshProducts")
    }

    /**
     * Processa campanha do Banner
     */
    private fun processBannerCampaign(campaign: Campaign) {
        try {
            // Armazena a campanha atual
            currentBannerCampaign = campaign

            Log.d(TAG, "Processando campanha de banner...")

            // Extrai os dados da campanha
            val data = campaign.data

            if (data == null) {
                Log.w(TAG, "Campanha sem dados!")
                showEmptyBanner()
                return
            }

            // Log ALL data received from MCP for debugging
            Log.d(TAG, "DADOS COMPLETOS DO MCP:")
            Log.d(TAG, "JSON completo: ${data.toString()}")

            val title = data.optString("titulo", "Banner Personalizado")
            val message = data.optString("mensagem", "")
            val ctaText = data.optString("textoBotao", "Ver Mais")
            val imageUrl = data.optString("imagemUrl", "")

            Log.d(TAG, "   Dados extraídos:")
            Log.d(TAG, "   Título: $title")
            Log.d(TAG, "   Mensagem: $message")
            Log.d(TAG, "   CTA: $ctaText")
            Log.d(TAG, "   Imagem URL: $imageUrl")
            Log.d(TAG, "   URL vazia? ${imageUrl.isEmpty()}")
            Log.d(TAG, "   URL tamanho: ${imageUrl.length}")

            // Atualiza UI
            runOnUiThread {
                displayBanner(title, message, ctaText, imageUrl)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao processar banner: ${e.message}")
            e.printStackTrace()
            showEmptyBanner()
        }
    }

    /**
     * Processa campanha de Produtos
     */
    private fun processProductsCampaign(campaign: Campaign) {
        try {
            // Armazena a campanha atual
            currentProductsCampaign = campaign

            Log.d(TAG, "Processando campanha de produtos...")

            // Extrai os dados da campanha
            val data = campaign.data

            if (data == null) {
                Log.w(TAG, "Campanha sem dados!")
                showEmptyProducts()
                return
            }

            // Extrai lista de produtos
            val product1 = data.optString("produto1", "Produto 1")
            val product2 = data.optString("produto2", "Produto 2")
            val product3 = data.optString("produto3", "Produto 3")

            Log.d(TAG, "   Produtos extraídos:")
            Log.d(TAG, "   1. $product1")
            Log.d(TAG, "   2. $product2")
            Log.d(TAG, "   3. $product3")

            runOnUiThread {
                displayProducts(product1, product2, product3)
            }

        } catch (e: Exception) {
            Log.e(TAG, "Erro ao processar produtos: ${e.message}")
            e.printStackTrace()
            showEmptyProducts()
        }
    }

    /**
     * Exibe banner na UI
     */
    private fun displayBanner(title: String, message: String, ctaText: String, imageUrl: String) {
        Log.d(TAG, "   displayBanner chamado com:")
        Log.d(TAG, "   title: $title")
        Log.d(TAG, "   message: $message")
        Log.d(TAG, "   ctaText: $ctaText")
        Log.d(TAG, "   imageUrl: $imageUrl")

        txtBannerTitle.text = title
        txtBannerMessage.text = message
        btnBannerAction.text = ctaText

        // Carrega imagem se URL foi fornecida
        if (imageUrl.isNotEmpty()) {
            Log.d(TAG, "   Tentando carregar imagem: $imageUrl")
            Log.d(TAG, "   ImageView existe? ${::imgBanner.isInitialized}")

            try {
                Glide.with(this)
                    .load(imageUrl)
                    .placeholder(android.R.color.darker_gray)
                    .error(android.R.drawable.ic_menu_report_image)
                    .listener(object : com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {
                        override fun onLoadFailed(
                            e: com.bumptech.glide.load.engine.GlideException?,
                            model: Any?,
                            target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>,
                            isFirstResource: Boolean
                        ): Boolean {
                            Log.e(TAG, "Falha ao carregar imagem: ${e?.message}")
                            e?.logRootCauses(TAG)
                            return false
                        }

                        override fun onResourceReady(
                            resource: android.graphics.drawable.Drawable,
                            model: Any,
                            target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>?,
                            dataSource: com.bumptech.glide.load.DataSource,
                            isFirstResource: Boolean
                        ): Boolean {
                            Log.d(TAG, "Imagem carregada com sucesso!")
                            return false
                        }
                    })
                    .into(imgBanner)

                imgBanner.visibility = View.VISIBLE
                Log.d(TAG, "   ImageView visibility setada para VISIBLE")
            } catch (e: Exception) {
                Log.e(TAG, "   Erro ao configurar Glide: ${e.message}")
                e.printStackTrace()
            }
        } else {
            Log.d(TAG, " Nenhuma URL de imagem fornecida (string vazia)")
            imgBanner.visibility = View.GONE
        }

        emptyBanner.visibility = View.GONE
        bannerContainer.visibility = View.VISIBLE

        Toast.makeText(this, "Banner carregado!", Toast.LENGTH_SHORT).show()
    }

    /**
     * Exibe produtos na UI
     */
    private fun displayProducts(product1: String, product2: String, product3: String) {
        txtProduct1.text = "• $product1"
        txtProduct2.text = "• $product2"
        txtProduct3.text = "• $product3"

        emptyProducts.visibility = View.GONE
        productsContainer.visibility = View.VISIBLE

        Toast.makeText(this, "Produtos carregados!", Toast.LENGTH_SHORT).show()
    }

    /**
     * Mostra estado vazio do banner
     */
    private fun showEmptyBanner() {
        runOnUiThread {
            bannerContainer.visibility = View.GONE
            emptyBanner.visibility = View.VISIBLE
        }
    }

    /**
     * Mostra estado vazio dos produtos
     */
    private fun showEmptyProducts() {
        runOnUiThread {
            productsContainer.visibility = View.GONE
            emptyProducts.visibility = View.VISIBLE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "ContentZoneActivity destruída")
    }
}
