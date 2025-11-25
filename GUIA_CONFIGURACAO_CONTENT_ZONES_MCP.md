# 📋 Guia Completo: Múltiplos CampaignHandlers (Simulando Content Zones)

⚠️ **IMPORTANTE**: O Android SDK **NÃO** possui Content Zones nativas como o Web SDK.

Este guia mostra como usar **múltiplos CampaignHandlers** para simular comportamento similar a Content Zones.

---

## 🎯 Objetivo

Criar múltiplas campanhas independentes (Campaign Targets) que funcionam como "zonas de conteúdo" separadas na mesma tela.

---

## 📱 O Que Foi Implementado no App

### Arquivos Criados/Modificados:

1. **[ContentZoneActivity.kt](app/src/main/java/com/example/poc_mcp/ContentZoneActivity.kt)** - Activity que solicita conteúdo de Content Zones
2. **[activity_content_zone.xml](app/src/main/res/layout/activity_content_zone.xml)** - Layout da tela de Content Zones
3. **[MainActivity.kt](app/src/main/java/com/example/poc_mcp/MainActivity.kt)** - Adicionado botão para navegar para Content Zones
4. **[AndroidManifest.xml](app/src/main/AndroidManifest.xml)** - Registrada a nova Activity

### Como Funciona:

1. Usuário clica em "VER CONTENT ZONES (PULL)" na MainActivity
2. App abre a ContentZoneActivity
3. Activity **registra 2 CampaignHandlers** (um para banner, outro para produtos)
4. Activity envia evento `ScreenView_ContentZone`
5. MCP verifica elegibilidade e **ENVIA** as campanhas dos 2 targets
6. Handlers recebem e processam as campanhas
7. UI é atualizada com os conteúdos
8. Botões "🔄 SOLICITAR" enviam novos eventos para re-trigger das campanhas

---

## 🔄 Diferença: Campanha Única vs Múltiplas Campanhas

| Aspecto | CampaignActivity (1 Handler) | ContentZoneActivity (2+ Handlers) |
|---------|------------------------------|-----------------------------------|
| **Handlers** | 1 CampaignHandler | 2+ CampaignHandlers independentes |
| **Targets** | "Banner Promocional" | "Content Zone - Banner", "Content Zone - Produtos" |
| **UI** | 1 área de conteúdo | 2+ áreas independentes |
| **Uso** | Mensagem única destacada | Múltiplas seções personalizadas |
| **Código** | `setCampaignHandler(handler, "Target1")` | `setCampaignHandler(handler1, "Target1")` + `setCampaignHandler(handler2, "Target2")` |

**⚠️ IMPORTANTE**: Ambos usam o modelo PUSH (MCP envia). A diferença é quantas campanhas independentes você gerencia.

---

## 🔧 Passo a Passo: Configuração no MCP

### PASSO 1: Acessar o Salesforce MCP

1. Faça login no Salesforce Marketing Cloud Personalization
2. Acesse: https://app.evergage.com (ou sua região específica)
3. Selecione seu **Dataset** (ex: "engage")

---

### PASSO 2: Criar a Primeira Campanha (Banner)

1. No menu lateral, navegue para:
   ```
   Mobile → Mobile Data Campaigns → New Campaign
   ```

2. Clique em **"Create Mobile Data Campaign"**

3. Preencha as informações básicas:
   - **Campaign Name**: `Content Zone - Banner`
   - **Description**: `Banner dinâmico usando múltiplos handlers`

4. **Campaign Target**:
   ```
   Content Zone - Banner
   ```

🚨 **ATENÇÃO: O Campaign Target DEVE ser EXATAMENTE igual ao do código!**

✅ Verifique se está **exatamente igual** ao valor em [ContentZoneActivity.kt:28](app/src/main/java/com/example/poc_mcp/ContentZoneActivity.kt#L28):
```kotlin
private const val TARGET_BANNER = "Content Zone - Banner"
```

---

### PASSO 3: Configurar o Payload (Dados) do Banner

Adicione os seguintes campos **key-value**:

| Campo | Tipo | Valor de Exemplo | Descrição |
|-------|------|------------------|-----------|
| `titulo` | String | `Oferta Exclusiva!` | Título do banner |
| `mensagem` | String | `Aproveite 40% de desconto em eletrônicos. Válido até domingo!` | Mensagem principal |
| `textoBotao` | String | `APROVEITAR AGORA` | Texto do botão CTA |
| `imagemUrl` | String | `https://image.email.samsclub.com.br/lib/fe8f12747463007a76/m/1/c642377a-25fc-4b48-913c-b47843ca2e6f.png` | URL da imagem do banner (opcional) |

**Como adicionar:**

1. Clique em **"Add Data Field"**
2. Para cada campo:
   - **Key**: Digite o nome do campo (ex: `titulo`)
   - **Type**: Selecione `String`
   - **Value**: Digite o valor (ex: `Oferta Exclusiva!`)
3. Clique em **"Add"**
4. Repita para todos os campos

**Exemplo de JSON resultante:**
```json
{
  "titulo": "Oferta Exclusiva!",
  "mensagem": "Aproveite 40% de desconto em eletrônicos. Válido até domingo!",
  "textoBotao": "APROVEITAR AGORA",
  "imagemUrl": "https://image.email.samsclub.com.br/lib/fe8f12747463007a76/m/1/c642377a-25fc-4b48-913c-b47843ca2e6f.png"
}
```

**💡 DICA**: O campo `imagemUrl` é opcional. Se não for fornecido, apenas o texto será exibido.

---

### PASSO 4: Configurar Regras de Ativação do Banner

#### 4.1 - Action Rules (Obrigatório)

1. Na seção **"Campaign-Wide Rules"**, clique em **"Target Pages or Experiences"**

2. Configure para disparar quando o usuário visualizar a tela:
   - **Rule Type**: `Action`
   - **Action Name**: `ScreenView_ContentZone`

3. Isso fará a campanha disparar quando o código executar:
   ```kotlin
   EventTracker.sendScreenViewEvent(this, "ContentZone")
   ```

#### 4.2 - Source Rules (Recomendado)

1. Adicione filtro por plataforma:
   - **Rule Type**: `Source`
   - **Source Type**: `Mobile App`
   - **Platform**: `Android`

#### 4.3 - Ativar a Campanha

1. **Priority**: `1`
2. **Status**: `Active` ✅
3. Clique em **"Save"** ou **"Publish"**

---

### PASSO 5: Criar a Segunda Campanha (Produtos)

Repita os PASSOS 2, 3 e 4 para criar a segunda campanha:

1. **Campaign Name**: `Content Zone - Produtos`
2. **Campaign Target**: `Content Zone - Produtos` (deve ser igual ao código!)

#### Payload:

| Campo | Tipo | Valor de Exemplo |
|-------|------|------------------|
| `produto1` | String | `iPhone 15 Pro - R$ 7.299,00` |
| `produto2` | String | `MacBook Air M2 - R$ 9.999,00` |
| `produto3` | String | `Apple Watch Ultra - R$ 6.499,00` |

**Exemplo de JSON:**
```json
{
  "produto1": "iPhone 15 Pro - R$ 7.299,00",
  "produto2": "MacBook Air M2 - R$ 9.999,00",
  "produto3": "Apple Watch Ultra - R$ 6.499,00"
}
```

**⚠️ IMPORTANTE**: Ambas as campanhas devem ter **Action Rule** com `ScreenView_ContentZone` para dispararem juntas!

---

## 🧪 Testando as Content Zones

### No App Android:

1. **Build e instale o app** no dispositivo/emulador

2. Abra o **Logcat** no Android Studio:
   ```
   View → Tool Windows → Logcat
   ```

3. Filtre por tag:
   ```
   ContentZoneActivity
   ```

4. **Execute o teste**:
   - Abra o app
   - Clique em **"VER CONTENT ZONES (PULL)"**
   - Aguarde alguns segundos

5. **Verifique os logs** (agora com debug detalhado):
   ```
   ContentZoneActivity: ========================================
   ContentZoneActivity: ContentZoneActivity iniciada
   ContentZoneActivity: 📝 Registrando handler para: Content Zone - Banner
   ContentZoneActivity: ✅ Handler de banner registrado
   ContentZoneActivity: 📝 Registrando handler para: Content Zone - Produtos
   ContentZoneActivity: ✅ Handler de produtos registrado
   EventTracker: 📤 Enviando evento: ScreenView_ContentZone
   ContentZoneActivity: 📥 Campanha recebida para Banner
   ContentZoneActivity: 📦 Processando campanha de banner...
   ContentZoneActivity: 📋 DADOS COMPLETOS DO MCP:
   ContentZoneActivity:    JSON completo: {"titulo":"Oferta Exclusiva!","mensagem":"Aproveite 40% de desconto...","textoBotao":"APROVEITAR AGORA","imagemUrl":"https://image.email.samsclub.com.br/..."}
   ContentZoneActivity: 📋 Dados extraídos:
   ContentZoneActivity:    Título: Oferta Exclusiva!
   ContentZoneActivity:    Mensagem: Aproveite 40% de desconto...
   ContentZoneActivity:    CTA: APROVEITAR AGORA
   ContentZoneActivity:    Imagem URL: https://image.email.samsclub.com.br/...
   ContentZoneActivity:    URL vazia? false
   ContentZoneActivity:    URL tamanho: 95
   ContentZoneActivity: 🎨 displayBanner chamado com:
   ContentZoneActivity:    title: Oferta Exclusiva!
   ContentZoneActivity:    message: Aproveite 40% de desconto...
   ContentZoneActivity:    ctaText: APROVEITAR AGORA
   ContentZoneActivity:    imageUrl: https://image.email.samsclub.com.br/...
   ContentZoneActivity: 🖼️ Tentando carregar imagem: https://image.email.samsclub.com.br/...
   ContentZoneActivity:    ImageView existe? true
   ContentZoneActivity:    ImageView visibility setada para VISIBLE
   ContentZoneActivity: ✅ Imagem carregada com sucesso!
   ```

6. **Na UI do app**, você deverá ver:
   - **Banner Principal**:
     - Imagem do banner (se URL foi fornecida)
     - Título, mensagem e botão CTA
   - **Produtos Recomendados**: Lista de 3 produtos
   - Toast notifications: "Banner carregado! 🎯" e "Produtos carregados! 📦"

7. **Teste os botões Refresh**:
   - Clique em **"🔄 SOLICITAR BANNER"** ou **"🔄 SOLICITAR PRODUTOS"**
   - Os botões enviam novos eventos que podem re-trigger as campanhas
   - Verifique os logs mostrando os eventos:
     ```
     EventTracker: 📤 Enviando evento: ButtonClick_RefreshBanner
     ```

---

## 🔍 Como Funciona o Código

### Código Simplificado (Múltiplos Handlers):

```kotlin
// 1. Registra handler para Banner
private fun registerBannerHandler() {
    val screen = Evergage.getInstance().getScreenForActivity(this)

    screen.setCampaignHandler(object : CampaignHandler {
        override fun handleCampaign(campaign: Campaign) {
            // MCP ENVIOU campanha do target "Content Zone - Banner"
            processBannerCampaign(campaign)
        }
    }, "Content Zone - Banner")  // Target específico
}

// 2. Registra handler para Produtos (independente!)
private fun registerProductsHandler() {
    val screen = Evergage.getInstance().getScreenForActivity(this)

    screen.setCampaignHandler(object : CampaignHandler {
        override fun handleCampaign(campaign: Campaign) {
            // MCP ENVIOU campanha do target "Content Zone - Produtos"
            processProductsCampaign(campaign)
        }
    }, "Content Zone - Produtos")  // Target diferente
}

// 3. Envia evento que dispara AMBAS as campanhas
EventTracker.sendScreenViewEvent(this, "ContentZone")
```

### Diferença para CampaignActivity (1 Handler):

**CampaignActivity (1 Handler):**
```kotlin
// Apenas 1 handler registrado
screen.setCampaignHandler(object : CampaignHandler {
    override fun handleCampaign(campaign: Campaign) {
        processCampaign(campaign)
    }
}, "Banner Promocional")
```

**ContentZoneActivity (2 Handlers):**
```kotlin
// Handler 1: Banner
screen.setCampaignHandler(handler1, "Content Zone - Banner")

// Handler 2: Produtos (executará independentemente!)
screen.setCampaignHandler(handler2, "Content Zone - Produtos")
```

---

## 🎨 Personalizando o Conteúdo

### Alterando Dados Dinamicamente

Você pode mudar os valores **sem atualizar o app**:

1. No MCP, edite a campanha ("Content Zone - Banner" ou "Content Zone - Produtos")
2. Altere os valores do payload (ex: título, produtos, mensagem)
3. Salve a campanha
4. No app, clique em **"🔄 SOLICITAR"** para enviar um novo evento
5. Se a campanha for re-triggered, o novo conteúdo será exibido

### Adicionando Novos Campos

**No MCP:**
```json
{
  "titulo": "Oferta Exclusiva!",
  "mensagem": "...",
  "textoBotao": "APROVEITAR AGORA",
  "imagemUrl": "https://exemplo.com/banner.jpg",     // NOVO
  "validadeAte": "31/12/2025",                       // NOVO
  "descontoPercentual": "40%"                        // NOVO
}
```

**No App ([ContentZoneActivity.kt:269](app/src/main/java/com/example/poc_mcp/ContentZoneActivity.kt#L269)):**
```kotlin
val imageUrl = data.optString("imagemUrl", "")
val validadeAte = data.optString("validadeAte", "")
val desconto = data.optString("descontoPercentual", "")

// A imagem já é carregada automaticamente se imagemUrl estiver presente!
// O código usa Glide para carregar imagens de forma eficiente:
if (imageUrl.isNotEmpty()) {
    Glide.with(this)
        .load(imageUrl)
        .placeholder(android.R.color.darker_gray)
        .error(android.R.drawable.ic_menu_report_image)
        .into(imgBanner)
    imgBanner.visibility = View.VISIBLE
}
```

---

## 🔍 Troubleshooting

### ❌ Campanhas Não São Recebidas

**Checklist:**

1. ✅ **Campaign Target** está **exatamente igual** no MCP e no código?
   - MCP: `Content Zone - Banner`
   - Código: `private const val TARGET_BANNER = "Content Zone - Banner"`
2. ✅ Campanhas estão com status **"Active"**?
3. ✅ **Action Rule** configurada para `ScreenView_ContentZone`?
4. ✅ SDK do Evergage inicializado corretamente? (veja logs de `PersonalizationApp`)
5. ✅ Internet está funcionando no dispositivo?
6. ✅ Credenciais corretas em [PersonalizationConfig.kt](app/src/main/java/com/example/poc_mcp/PersonalizationConfig.kt)?

### ❌ Screen é null

Se você ver no log:
```
❌ Screen é null! Não foi possível buscar conteúdo
```

**Possíveis causas:**
- Activity não foi associada corretamente ao Evergage
- SDK não foi inicializado
- Tentativa de buscar conteúdo antes do SDK estar pronto

**Solução:**
- Sempre busque conteúdo em `onStart()` ou depois
- Verifique inicialização em [PersonalizationApp.kt](app/src/main/java/com/example/poc_mcp/PersonalizationApp.kt)

### ⚠️ Payload Vazio

Se você ver:
```
⚠️ Payload vazio!
```

**Possíveis causas:**
1. Campanha não tem campos configurados no payload
2. Usuário não se qualifica para as regras de segmentação
3. Campanha expirou

**Solução:**
- Verifique se os campos (titulo, mensagem, etc.) estão configurados no payload da campanha
- Certifique-se de que há pelo menos uma campanha ativa
- Revise regras de segmentação (use "All Users" para testes)
- Verifique as datas de agendamento da campanha

### ⚠️ Apenas UMA das duas campanhas é recebida

Se apenas o banner OU apenas os produtos aparecem:

**Possíveis causas:**
1. Uma das campanhas não está ativa
2. Campaign Targets diferentes
3. Uma campanha não tem a Action Rule correta

**Solução:**
- Ambas devem ter **status Active**
- Ambas devem ter **Action Rule** com `ScreenView_ContentZone`
- Verifique os **Campaign Targets** estão corretos e diferentes entre si

### 🖼️ Imagem Não Aparece

Se a imagem não está sendo exibida no banner:

**Checklist:**

1. ✅ URL da imagem está correta no MCP?
   - Teste a URL no navegador para verificar se a imagem carrega
2. ✅ Campo `imagemUrl` está configurado no payload?
3. ✅ Permissão de INTERNET está no AndroidManifest?
   - Deve ter: `<uses-permission android:name="android.permission.INTERNET" />`
4. ✅ A URL usa HTTPS? (HTTP pode não funcionar em dispositivos recentes)

**Logs de debug detalhados (versão atualizada):**

Agora o app possui logs muito mais detalhados para debug de imagens:

```
✅ SUCESSO - Imagem carregando corretamente:
ContentZoneActivity: 📋 DADOS COMPLETOS DO MCP:
ContentZoneActivity:    JSON completo: {"titulo":"...","imagemUrl":"https://..."}
ContentZoneActivity:    Imagem URL: https://image.email.samsclub.com.br/...
ContentZoneActivity:    URL vazia? false
ContentZoneActivity:    URL tamanho: 95
ContentZoneActivity: 🖼️ Tentando carregar imagem: https://...
ContentZoneActivity:    ImageView existe? true
ContentZoneActivity:    ImageView visibility setada para VISIBLE
ContentZoneActivity: ✅ Imagem carregada com sucesso!

❌ PROBLEMA - URL no campo errado:
ContentZoneActivity: 📋 DADOS COMPLETOS DO MCP:
ContentZoneActivity:    JSON completo: {"titulo":"https://image...", "mensagem":"..."}
ContentZoneActivity:    Imagem URL:
ContentZoneActivity:    URL vazia? true
ContentZoneActivity: ⚠️ Nenhuma URL de imagem fornecida (string vazia)

❌ PROBLEMA - URL com erro/inacessível:
ContentZoneActivity: 🖼️ Tentando carregar imagem: https://...
ContentZoneActivity:    ImageView existe? true
ContentZoneActivity: ❌ Falha ao carregar imagem: Failed to load resource
```

**Como interpretar os logs:**

1. **"JSON completo"** - Mostra TODOS os campos que o MCP está enviando
   - Se a URL aparecer aqui em `titulo` ou `mensagem`, o campo está errado no MCP
   - Deve aparecer em `imagemUrl`

2. **"URL vazia? true"** - O campo `imagemUrl` não foi enviado ou está vazio
   - Verifique a configuração do payload no MCP

3. **"❌ Falha ao carregar imagem"** - Glide não conseguiu baixar a imagem
   - URL pode estar incorreta
   - Imagem pode não estar acessível
   - Pode ser problema de rede/HTTPS

**Exemplo de URL válida (testada):**
```
https://image.email.samsclub.com.br/lib/fe8f12747463007a76/m/1/c642377a-25fc-4b48-913c-b47843ca2e6f.png
```

**Configuração correta no MCP:**
```json
{
  "titulo": "Oferta Especial",
  "mensagem": "Aproveite 40% de desconto",
  "textoBotao": "APROVEITAR",
  "imagemUrl": "https://image.email.samsclub.com.br/lib/fe8f12747463007a76/m/1/c642377a-25fc-4b48-913c-b47843ca2e6f.png"
}
```

⚠️ **ERRO COMUM**: Colocar a URL no campo `titulo` ou `mensagem` ao invés de `imagemUrl`

---

## 📊 Casos de Uso Recomendados

### 1. Home com Múltiplas Seções Personalizadas

**Campaign Targets**:
- `Home Banner Top`
- `Home Featured Products`
- `Home Special Offer`

**Uso**: Exibir 3 seções independentes na tela principal

**Código**:
```kotlin
override fun onStart() {
    super.onStart()

    // Registra 3 handlers diferentes
    screen.setCampaignHandler(bannerHandler, "Home Banner Top")
    screen.setCampaignHandler(productsHandler, "Home Featured Products")
    screen.setCampaignHandler(offerHandler, "Home Special Offer")

    // Evento dispara as 3 campanhas
    EventTracker.sendScreenViewEvent(this, "Home")
}
```

---

### 2. Tela de Produto com Conteúdo Contextual

**Campaign Targets**:
- `Product Page Banner`
- `Product Recommendations`
- `Product Cross-sell`

**Uso**: Mostrar banner, produtos relacionados e cross-sell na página de produto

**Evento com contexto**:
```kotlin
screen.trackAction("ViewProduct", mapOf(
    "productId" to "12345",
    "category" to "Electronics"
))
```

---

### 3. Checkout com Múltiplas Mensagens

**Campaign Targets**:
- `Checkout Shipping Message`
- `Checkout Discount Offer`
- `Checkout Upsell`

**Uso**: Mensagens sobre frete, desconto e upsell baseadas no carrinho

**Segmentação no MCP**:
- Shipping: "Faltam R$ X para frete grátis"
- Discount: "Use código SAVE10"
- Upsell: "Clientes também compraram..."

---

## 💡 Melhores Práticas

### 1. Evitar Campanhas Duplicadas

Sempre verifique se a campanha já foi processada:

```kotlin
private var currentBannerCampaign: Campaign? = null

screen.setCampaignHandler(object : CampaignHandler {
    override fun handleCampaign(campaign: Campaign) {
        // Evita processar duplicata
        if (campaign == currentBannerCampaign) {
            Log.d(TAG, "⚠️ Campanha duplicada - ignorando")
            return
        }

        currentBannerCampaign = campaign
        processBannerCampaign(campaign)
    }
}, "Content Zone - Banner")
```

### 2. Fallback Content

Sempre tenha conteúdo padrão caso o MCP não retorne nada:

```kotlin
val title = payload?.optString("titulo", "Confira nossas ofertas!")
val message = payload?.optString("mensagem", "Produtos incríveis te esperando")
val ctaText = payload?.optString("textoBotao", "Ver Produtos")
```

### 3. Remover Handlers no onStop()

Sempre limpe os handlers quando a Activity não estiver visível:

```kotlin
override fun onStop() {
    super.onStop()

    // Remove todos os handlers
    val screen = Evergage.getInstance().getScreenForActivity(this)
    screen?.setCampaignHandler(null, "Content Zone - Banner")
    screen?.setCampaignHandler(null, "Content Zone - Produtos")
}
```

### 4. Error Handling

Sempre trate erros graciosamente:

```kotlin
try {
    screen.setCampaignHandler(object : CampaignHandler {
        override fun handleCampaign(campaign: Campaign) {
            processBannerCampaign(campaign)
        }
    }, "Content Zone - Banner")
} catch (e: Exception) {
    Log.e(TAG, "Erro ao registrar handler: ${e.message}")
    showEmptyBanner() // Exibe estado vazio
}
```

---

## 📈 Quando Usar Múltiplos Handlers

### Use Múltiplos CampaignHandlers quando:

✅ Precisa de **múltiplas seções independentes** na mesma tela
✅ Cada seção tem **conteúdo diferente** (banner, produtos, ofertas, etc.)
✅ Quer **personalização granular** de cada área da UI
✅ Necessita **atualizar seções separadamente**
✅ Quer **testar A/B em diferentes seções** da mesma tela

### Use Handler Único (CampaignActivity) quando:

✅ Apenas **uma mensagem/conteúdo** destacado na tela
✅ Conteúdo é **promocional/urgente** (ofertas especiais, alertas)
✅ Quer **simplicidade** e foco em uma ação
✅ Campanha tem caráter **temporário** (Black Friday, lançamentos)

### Diferença vs Web SDK Content Zones:

⚠️ **Android SDK**: Usa CampaignHandlers (modelo PUSH - MCP envia)
✅ **Web SDK**: Tem Content Zones nativas (modelo PULL - app solicita)

Ambos atingem o mesmo resultado, mas com APIs diferentes!

---

## 📚 Referências

- [Documentação Oficial - CampaignHandler](https://developer.salesforce.com/docs/marketing/personalization/references/personalization-android-sdk/campaignhandler.html)
- [Código - ContentZoneActivity.kt](app/src/main/java/com/example/poc_mcp/ContentZoneActivity.kt) - Múltiplos handlers
- [Código - CampaignActivity.kt](app/src/main/java/com/example/poc_mcp/CampaignActivity.kt) - Handler único
- [Guia de Data Campaigns](GUIA_CONFIGURACAO_CAMPANHAS_MCP.md)

---

## 🎯 Resumo Executivo

**O que você pode fazer agora:**

✅ Criar **múltiplas seções independentes** na mesma tela
✅ Personalizar cada seção com **campanhas diferentes**
✅ Testar **diferentes conteúdos** sem atualizar o app
✅ Implementar **refresh manual** enviando novos eventos
✅ Segmentar usuários para cada campanha separadamente

**Diferenças Chave:**

| Handler Único | Múltiplos Handlers |
|---------------|-------------------|
| 1 Campaign Target | 2+ Campaign Targets |
| 1 área de conteúdo | 2+ áreas independentes |
| Mensagem simples destacada | Seções completas personalizadas |
| Código mais simples | Código modular para cada seção |

**Próximos passos:**

1. Configure as 2 campanhas no MCP:
   - `Content Zone - Banner`
   - `Content Zone - Produtos`
2. Ambas com **Action Rule**: `ScreenView_ContentZone`
3. Teste no app clicando em "VER CONTENT ZONES (PULL)"
4. Use os botões "🔄 SOLICITAR" para enviar novos eventos
5. Configure personalização e segmentação para cada campanha

---

**Dúvidas?** Consulte o Logcat e a documentação oficial do Salesforce MCP!
