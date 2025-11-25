# 📋 Guia Completo: Configuração de Campanhas no Salesforce MCP

Este guia mostra **passo a passo** como configurar uma campanha de dados móveis no Salesforce Marketing Cloud Personalization (MCP) para funcionar com o app Android.

---

## 🎯 Objetivo

Criar uma campanha que envia dados dinâmicos (banner promocional) para o app quando o usuário visualizar a tela de campanhas.

---

## 📱 O Que Foi Implementado no App

### Arquivos Criados/Modificados:

1. **[CampaignActivity.kt](app/src/main/java/com/example/poc_mcp/CampaignActivity.kt)** - Activity que recebe e exibe campanhas
2. **[activity_campaign.xml](app/src/main/res/layout/activity_campaign.xml)** - Layout da tela de campanhas
3. **[MainActivity.kt](app/src/main/java/com/example/poc_mcp/MainActivity.kt)** - Adicionado botão para navegar para campanhas
4. **[AndroidManifest.xml](app/src/main/AndroidManifest.xml)** - Registrada a nova Activity

### Como Funciona:

1. Usuário clica em "VER CAMPANHAS" na MainActivity
2. App abre a CampaignActivity
3. CampaignActivity envia evento `ScreenView_Campaign` para o MCP
4. MCP verifica se há campanhas elegíveis
5. Se houver, MCP envia os dados da campanha para o app
6. CampaignHandler recebe e processa os dados
7. UI é atualizada com o conteúdo da campanha

---

## 🔧 Passo a Passo: Configuração no MCP

### PASSO 1: Acessar o Salesforce MCP

1. Faça login no Salesforce Marketing Cloud Personalization
2. Acesse: https://app.evergage.com (ou sua região específica)
3. Selecione seu **Dataset** (ex: "engage")

---

### PASSO 2: Criar a Campanha

1. No menu lateral, navegue para:
   ```
   Mobile → Mobile Data Campaigns → New Campaign
   ```

2. Clique em **"Create Mobile Data Campaign"**

3. Preencha as informações básicas:
   - **Campaign Name**: `Banner Promocional - Android`
   - **Description**: `Campanha de teste para demonstrar CampaignHandler`

---

### PASSO 3: Definir o Campaign Target

🚨 **ATENÇÃO: Este valor DEVE ser EXATAMENTE igual ao do código!**

1. No campo **"Campaign Target"**, digite:
   ```
   Banner Promocional
   ```

2. ✅ Verifique se está **exatamente igual** ao valor em [CampaignActivity.kt:18](app/src/main/java/com/example/poc_mcp/CampaignActivity.kt#L18):
   ```kotlin
   private const val CAMPAIGN_TARGET = "Banner Promocional"
   ```

---

### PASSO 4: Configurar os Dados da Campanha (Payload)

Adicione os seguintes campos **key-value**:

| Campo | Tipo | Valor de Exemplo | Descrição |
|-------|------|------------------|-----------|
| `titulo` | String | `Oferta Especial!` | Título do banner |
| `mensagem` | String | `Aproveite 50% de desconto em todos os produtos até domingo!` | Mensagem principal |
| `desconto` | String | `50% OFF` | Badge de desconto |
| `textoBotao` | String | `APROVEITAR AGORA` | Texto do botão CTA |

**Como adicionar:**

1. Clique em **"Add Data Field"**
2. Para cada campo:
   - **Key**: Digite o nome do campo (ex: `titulo`)
   - **Type**: Selecione `String`
   - **Value**: Digite o valor (ex: `Oferta Especial!`)
3. Clique em **"Add"**
4. Repita para todos os campos

**Exemplo de JSON resultante:**
```json
{
  "titulo": "Oferta Especial!",
  "mensagem": "Aproveite 50% de desconto em todos os produtos até domingo!",
  "desconto": "50% OFF",
  "textoBotao": "APROVEITAR AGORA"
}
```

---

### PASSO 5: Configurar Regras de Ativação (IMPORTANTE!)

🚨 **Sem regras, a campanha NÃO será enviada!**

#### 5.1 - Action Rules (Obrigatório)

1. Na seção **"Campaign-Wide Rules"**, clique em **"Target Pages or Experiences"**

2. Configure para disparar quando o usuário visualizar a tela de campanhas:
   - **Rule Type**: `Action`
   - **Action Name**: `ScreenView_Campaign`

3. Isso fará a campanha disparar quando o código executar:
   ```kotlin
   EventTracker.sendScreenViewEvent(this, "Campaign")
   ```

#### 5.2 - Source Rules (Recomendado)

1. Adicione filtro por plataforma:
   - **Rule Type**: `Source`
   - **Source Type**: `Mobile App`
   - **Platform**: `Android`

2. (Opcional) Filtre por app específico usando o `applicationId`:
   - **App ID**: `com.example.poc_mcp`

---

### PASSO 6: Configurar Prioridade e Agendamento

1. **Priority**: `1` (ou conforme sua estratégia)

2. **Scheduling**:
   - **Start Date**: Data/hora atual
   - **End Date**: Deixe em branco (ou defina um prazo)

3. **Status**: `Active` ✅

---

### PASSO 7: Publicar a Campanha

1. Revise todas as configurações:
   - ✅ Campaign Target: `Banner Promocional`
   - ✅ Dados configurados (titulo, mensagem, etc)
   - ✅ Action Rule: `ScreenView_Campaign`
   - ✅ Status: Active

2. Clique em **"Save"** ou **"Publish"**

3. ✅ Campanha está pronta!

---

## 🧪 Testando a Campanha

### No App Android:

1. **Build e instale o app** no dispositivo/emulador

2. Abra o **Logcat** no Android Studio:
   ```
   View → Tool Windows → Logcat
   ```

3. Filtre por tag:
   ```
   CampaignActivity
   ```

4. **Execute o teste**:
   - Abra o app
   - Clique em **"VER CAMPANHAS"**
   - Aguarde alguns segundos

5. **Verifique os logs**:
   ```
   CampaignActivity: ========================================
   CampaignActivity: CampaignActivity iniciada - Registrando handler
   CampaignActivity: ✅ CampaignHandler registrado para: Banner Promocional
   EventTracker: 📤 Enviando evento: ScreenView_Campaign
   CampaignActivity: 🎯 ====================================
   CampaignActivity: 🎯 CAMPANHA RECEBIDA!
   CampaignActivity: 📦 Processando dados da campanha...
   CampaignActivity: 📋 Dados extraídos:
   CampaignActivity:    Título: Oferta Especial!
   CampaignActivity:    Mensagem: Aproveite 50% de desconto...
   CampaignActivity:    Desconto: 50% OFF
   CampaignActivity:    CTA: APROVEITAR AGORA
   CampaignActivity: ✅ Campanha exibida com sucesso!
   ```

6. **Na UI do app**, você deverá ver:
   - Banner com título "Oferta Especial!"
   - Badge "50% OFF"
   - Mensagem promocional
   - Botão "APROVEITAR AGORA"

---

## 🎨 Personalizando a Campanha

### Alterando Dados da Campanha

Você pode mudar os valores **sem precisar atualizar o app**:

1. No MCP, edite a campanha
2. Altere os valores (ex: desconto de 50% para 70%)
3. Salve
4. Reabra o app → Nova campanha será recebida!

### Adicionando Novos Campos

**No MCP:**
```json
{
  "titulo": "Oferta Especial!",
  "mensagem": "...",
  "desconto": "50% OFF",
  "textoBotao": "APROVEITAR AGORA",
  "imagemUrl": "https://exemplo.com/imagem.jpg",    // NOVO
  "validadeAte": "2025-12-31"                       // NOVO
}
```

**No App ([CampaignActivity.kt:172](app/src/main/java/com/example/poc_mcp/CampaignActivity.kt#L172)):**
```kotlin
val imageUrl = data.optString("imagemUrl", "")
val validadeAte = data.optString("validadeAte", "")

// Use os novos campos na UI
```

---

## 🔍 Troubleshooting

### ❌ Campanha Não Está Sendo Recebida

**Checklist:**

1. ✅ Campaign Target está **exatamente igual** no MCP e no código?
2. ✅ Campanha está com status **"Active"**?
3. ✅ Action Rule configurada para `ScreenView_Campaign`?
4. ✅ SDK do Evergage inicializado corretamente? (veja logs de `PersonalizationApp`)
5. ✅ Internet está funcionando no dispositivo?
6. ✅ Credenciais corretas em [PersonalizationConfig.kt](app/src/main/java/com/example/poc_mcp/PersonalizationConfig.kt)?

### ❌ Erro ao Processar Dados

**Possíveis causas:**

1. Nome dos campos no MCP diferente do código
2. Tipo de dado incompatível
3. Campanha sem dados (data = null)

**Solução:**
- Sempre use `optString()` com valor default
- Adicione try-catch ao processar dados
- Valide antes de usar

### ⚠️ Campanha Duplicada

Se você ver no log:
```
⚠️ Campanha duplicada - ignorando
```

Isso é **normal**! O código compara campanhas para evitar re-renderização desnecessária.

---

## 📊 Monitoramento no MCP

### Verificar se a Campanha Está Funcionando:

1. No MCP, vá para a campanha criada
2. Clique em **"Reports"** ou **"Analytics"**
3. Verifique:
   - **Impressions**: Quantas vezes a campanha foi enviada
   - **Clicks**: Quantos usuários clicaram no CTA
   - **Conversion Rate**: Taxa de conversão

### Debug em Tempo Real:

1. No MCP, use a ferramenta **"Event Stream"**
2. Filtre pelo seu User ID (veja logs de `PersonalizationApp`)
3. Você verá eventos sendo enviados em tempo real

---

## 💡 Exemplos de Campanhas Adicionais

### 1. Oferta Personalizada no Carrinho

**Campaign Target**: `Cart Promotion`

**Dados:**
```json
{
  "tipo": "frete_gratis",
  "valorMinimo": "R$ 100,00",
  "mensagem": "Falta apenas R$ 20,00 para ganhar frete grátis!"
}
```

**Trigger**: Quando usuário visualiza carrinho com valor < R$ 100

---

### 2. Produto em Destaque na Home

**Campaign Target**: `Featured Product`

**Dados:**
```json
{
  "produtoId": "12345",
  "produtoNome": "iPhone 15 Pro",
  "preco": "R$ 7.999,00",
  "descontoPercentual": "15%",
  "imagemUrl": "https://...",
  "estoque": "Últimas unidades!"
}
```

**Trigger**: Quando usuário abre a home

---

### 3. Notificação In-App Personalizada

**Campaign Target**: `In-App Message`

**Dados:**
```json
{
  "titulo": "Bem-vindo de volta!",
  "mensagem": "Vimos que você abandonou seu carrinho. Que tal finalizar a compra?",
  "tipo": "alerta",
  "acao": "abrir_carrinho"
}
```

**Trigger**: Quando usuário retorna ao app após 24h

---

## 📚 Referências

- [Documentação Oficial - CampaignHandler](https://developer.salesforce.com/docs/marketing/personalization/references/personalization-android-sdk/campaignhandler.html)
- [Código - CampaignActivity.kt](app/src/main/java/com/example/poc_mcp/CampaignActivity.kt)
- [Código - PersonalizationConfig.kt](app/src/main/java/com/example/poc_mcp/PersonalizationConfig.kt)

---

## 🎯 Resumo Executivo

**O que você pode fazer agora:**

✅ Criar campanhas personalizadas sem atualizar o app
✅ Testar diferentes mensagens e ofertas em tempo real
✅ Segmentar usuários por comportamento
✅ Fazer testes A/B de conteúdo
✅ Personalizar a experiência baseada em ações do usuário

**Próximos passos:**

1. Crie campanhas para diferentes telas do app
2. Configure regras de segmentação avançadas
3. Implemente tracking de conversões
4. Integre com outras features do MCP (recomendações, etc)

---

**Dúvidas?** Consulte o Logcat e a documentação oficial do Salesforce MCP!
