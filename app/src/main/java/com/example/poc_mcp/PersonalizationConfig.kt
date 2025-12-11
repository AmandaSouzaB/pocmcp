package com.example.poc_mcp


object PersonalizationConfig {
    // ========== CONFIGURE SUAS CREDENCIAIS AQUI ==========
    //  SUBSTITUA com suas credenciais reais do Salesforce
    const val ACCOUNT_KEY = "z55653z555563ddp3o3e3d3n3m089556411"  // Sua Account Key
    const val DATASET = "engage"                              // Seu Dataset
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