package com.example.poc_mcp


object PersonalizationConfig {
    // ========== CONFIGURE SUAS CREDENCIAIS AQUI ==========
    //  SUBSTITUA com suas credenciais reais do Salesforce
    const val ACCOUNT_KEY = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx"  // Sua Account Key
    const val DATASET = "XXXXXX"                              // Seu Dataset
    const val REGION = "us-5"                                 // Sua região

    // ========== CONTENT ZONES ==========
    // Defina os nomes exatos que você vai configurar no Salesforce
    const val CONTENT_ZONE_BANNER_PRINCIPAL = "Banner Principal"
    const val CONTENT_ZONE_BANNER_SECUNDARIO = "Banner Secundário"
    const val CONTENT_ZONE_OFERTAS = "Ofertas Especiais"

    // ========== CONFIGURAÇÕES DO APP ==========
    const val CHANNEL = "Mobile"
    const val CURRENCY = "BRL"
    const val LOCALE = "pt_BR"
}