# 👤 Guia: Atributos de Usuário no MCP

Este guia explica como enviar atributos personalizados (nome, CPF, email, etc.) junto com eventos para personalização e segmentação no Salesforce Marketing Cloud Personalization.

---

## 🎯 O Que São Atributos de Usuário?

Atributos de usuário são dados associados a um usuário específico que o MCP usa para:

1. **Identificar o usuário** entre sessões e dispositivos
2. **Segmentar campanhas** baseadas em características do usuário
3. **Personalizar conteúdo** de acordo com o perfil
4. **Analisar comportamento** de grupos específicos

---

## 📱 Como Implementar

### 1. Definir Atributos do Usuário

Os atributos são definidos no início da sessão, tipicamente quando o app é aberto ou quando o usuário faz login:

```kotlin
// Em MainActivity.kt ou após login
val userAttributes = mapOf(
    "nome" to "João Silva",
    "cpf" to "123.456.789-00",
    "email" to "joao.silva@example.com",
    "telefone" to "(11) 98765-4321",
    "segmento" to "Premium",
    "dataCadastro" to "2024-01-15"
)

// Envia evento com atributos
EventTracker.sendAppOpenedEvent(this, userAttributes)
```

### 2. Como Funciona Internamente

O código faz duas coisas:

1. **Identifica o usuário** usando `setUserId()` com CPF ou email
2. **Registra os atributos** para uso em segmentação

```kotlin
// O que acontece internamente:
Evergage.getInstance().setUserId("123.456.789-00")
// Atributos ficam disponíveis para segmentação no MCP
```

---

## 📊 Atributos Suportados

### Atributos Padrão Recomendados:

| Atributo | Tipo | Descrição | Exemplo |
|----------|------|-----------|---------|
| `userId` | String | ID único do usuário (prioritário) | `"user_12345"` |
| `cpf` | String | CPF do usuário (usado como ID se userId não existir) | `"123.456.789-00"` |
| `email` | String | Email do usuário | `"joao@example.com"` |
| `nome` | String | Nome completo | `"João Silva"` |
| `telefone` | String | Telefone | `"(11) 98765-4321"` |
| `segmento` | String | Segmento do cliente | `"Premium"`, `"VIP"`, `"Regular"` |
| `dataCadastro` | String | Data de cadastro | `"2024-01-15"` |

### Atributos Customizados:

Você pode adicionar qualquer atributo personalizado:

```kotlin
val userAttributes = mapOf(
    // Atributos padrão
    "cpf" to "123.456.789-00",
    "nome" to "João Silva",

    // Atributos customizados
    "nivelFidelidade" to "Ouro",
    "cidadePreferida" to "São Paulo",
    "categoriaFavorita" to "Eletrônicos",
    "valorUltimaCompra" to "1.299,00",
    "qtdCompras" to "15",
    "ultimaVisita" to "2025-01-15"
)
```

---

## 🔧 Exemplos de Uso

### Exemplo 1: App Opened com Atributos

```kotlin
override fun onStart() {
    super.onStart()

    // Simula dados do usuário (em produção, buscar do sistema de auth)
    val userAttributes = mapOf(
        "cpf" to "123.456.789-00",
        "nome" to "João Silva",
        "email" to "joao@example.com",
        "segmento" to "Premium"
    )

    // Envia evento identificando o usuário
    EventTracker.sendAppOpenedEvent(this, userAttributes)
}
```

### Exemplo 2: Screen View com Atributos

```kotlin
// Visualização de tela com contexto do usuário
val userAttributes = mapOf(
    "cpf" to "123.456.789-00",
    "segmento" to "VIP",
    "valorCarrinho" to "599,90"
)

EventTracker.sendScreenViewEvent(this, "Checkout", userAttributes)
```

### Exemplo 3: Após Login

```kotlin
fun onLoginSuccess(user: User) {
    val userAttributes = mapOf(
        "userId" to user.id,
        "cpf" to user.cpf,
        "nome" to user.nome,
        "email" to user.email,
        "telefone" to user.telefone,
        "segmento" to user.segmento,
        "dataCadastro" to user.dataCadastro
    )

    // Identifica o usuário no MCP
    EventTracker.setUserAttributes(this, userAttributes)

    // Envia evento de login
    EventTracker.sendEvent(this, "Login_Success", userAttributes)
}
```

### Exemplo 4: Evento de Compra com Contexto

```kotlin
fun onPurchaseComplete(order: Order) {
    val userAttributes = mapOf(
        "cpf" to order.userCpf,
        "segmento" to order.userSegment,
        "valorPedido" to order.total.toString(),
        "qtdItens" to order.items.size.toString(),
        "metodoPagamento" to order.paymentMethod,
        "cupomUsado" to order.couponCode
    )

    EventTracker.sendEvent(this, "Purchase_Completed", userAttributes)
}
```

---

## 📋 Logs Detalhados

Quando você envia atributos, o app gera logs detalhados no Logcat:

```
EventTracker: 📤 Enviando evento: AppOpened
EventTracker:    Atributos do usuário:
EventTracker:       nome: João Silva
EventTracker:       cpf: 123.456.789-00
EventTracker:       email: joao.silva@example.com
EventTracker:       telefone: (11) 98765-4321
EventTracker:       segmento: Premium
EventTracker:       dataCadastro: 2024-01-15
EventTracker: 👤 Definindo identificação do usuário:
EventTracker:    User ID: 123.456.789-00
EventTracker:    nome = João Silva
EventTracker:    cpf = 123.456.789-00
EventTracker:    email = joao.silva@example.com
EventTracker:    telefone = (11) 98765-4321
EventTracker:    segmento = Premium
EventTracker:    dataCadastro = 2024-01-15
EventTracker: ✅ Usuário identificado: 123.456.789-00
EventTracker: 📝 Atributos registrados (6 atributos)
EventTracker:    Estes atributos podem ser usados para segmentação no MCP
EventTracker: ✅ Evento enviado: AppOpened
```

---

## 🎨 Usando Atributos para Segmentação no MCP

### 1. Criar Segmento Baseado em Atributos

No MCP, você pode criar regras de segmentação usando os atributos enviados:

**Exemplo: Usuários Premium**
```
Segmento: "Usuários Premium"
Regra: user.segmento == "Premium"
```

**Exemplo: Usuários com Carrinho Alto**
```
Segmento: "Alto Valor de Carrinho"
Regra: user.valorCarrinho > 500
```

**Exemplo: Usuários de São Paulo**
```
Segmento: "Região SP"
Regra: user.cidade == "São Paulo"
```

### 2. Personalizar Campanhas

Use os atributos para personalizar o conteúdo das campanhas:

**Campaign Rule:**
```javascript
// Apenas para usuários Premium
user.segmento === "Premium"
```

**Payload Dinâmico:**
```json
{
  "titulo": "Olá {{user.nome}}!",
  "mensagem": "Oferta exclusiva para clientes {{user.segmento}}",
  "desconto": "{{user.segmento === 'Premium' ? '40%' : '20%'}}"
}
```

### 3. Exemplo de Campanha Segmentada

**Campaign: "Oferta Premium"**
- **Campaign Target**: `Content Zone - Banner`
- **Action Rule**: `ScreenView_Home`
- **User Segment Rule**: `user.segmento === "Premium"`
- **Payload**:
```json
{
  "titulo": "Bem-vindo de volta, {{user.nome}}!",
  "mensagem": "Como cliente Premium, você tem 40% de desconto!",
  "textoBotao": "APROVEITAR OFERTA",
  "imagemUrl": "https://example.com/banner-premium.png"
}
```

---

## 🔍 Verificando no MCP

Para verificar se os atributos estão sendo enviados corretamente:

1. Acesse o MCP: https://app.evergage.com
2. Navegue para **Audiences → User Profiles**
3. Busque pelo CPF ou email do usuário
4. Verifique se os atributos aparecem no perfil

---

## 💡 Melhores Práticas

### ✅ Fazer:

1. **Sempre identificar o usuário** com CPF, email ou userId
2. **Enviar atributos no início da sessão** (AppOpened ou após login)
3. **Usar nomes de atributos consistentes** (sempre `"segmento"`, não às vezes `"segment"`)
4. **Validar dados antes de enviar** (CPF formatado, email válido, etc.)
5. **Atualizar atributos quando mudarem** (ex: após upgrade de segmento)

### ❌ Evitar:

1. **Não enviar dados sensíveis desnecessários** (senhas, tokens, etc.)
2. **Não enviar atributos nulos ou vazios**
3. **Não usar nomes de atributos muito longos** (máx 50 caracteres)
4. **Não enviar atributos em TODOS os eventos** (apenas quando relevante)

---

## 📊 Tipos de Dados Suportados

O MCP suporta os seguintes tipos de dados:

| Tipo | Exemplo | Uso |
|------|---------|-----|
| String | `"João Silva"` | Nomes, CPF, email, etc. |
| Number | `1299.99` | Valores, quantidades |
| Boolean | `true` / `false` | Flags (ex: `"isPremium"`) |
| Date | `"2024-01-15"` | Datas (formato ISO 8601) |

**Nota**: No código, todos os valores são enviados como String. O MCP faz a conversão automaticamente baseada no tipo configurado.

---

## 🧪 Testando

### 1. Execute o App

```bash
./gradlew assembleDebug
# Instale no dispositivo/emulador
```

### 2. Verifique os Logs

Filtre no Logcat por `EventTracker`:

```
adb logcat -s EventTracker
```

### 3. Verifique no MCP

- Acesse User Profiles no MCP
- Busque pelo CPF: `123.456.789-00`
- Confirme que os atributos aparecem no perfil

---

## 🔄 Atualizando Atributos

Atributos podem ser atualizados a qualquer momento:

```kotlin
// Quando o usuário fizer upgrade para Premium
fun onUpgradeToPremium() {
    val updatedAttributes = mapOf(
        "cpf" to currentUser.cpf,
        "segmento" to "Premium",  // Atualizado
        "dataUpgrade" to "2025-01-18"  // Novo atributo
    )

    EventTracker.setUserAttributes(this, updatedAttributes)
    EventTracker.sendEvent(this, "Upgrade_Premium", updatedAttributes)
}
```

---

## 📚 Referências

- [Documentação Oficial - User Identification](https://developer.salesforce.com/docs/marketing/personalization/guide/identify-users.html)
- [Código - EventTracker.kt](app/src/main/java/com/example/poc_mcp/utils/EventTracker.kt)
- [Código - MainActivity.kt](app/src/main/java/com/example/poc_mcp/MainActivity.kt)
- [Guia de Campanhas](GUIA_CONFIGURACAO_CAMPANHAS_MCP.md)
- [Guia de Content Zones](GUIA_CONFIGURACAO_CONTENT_ZONES_MCP.md)

---

## 🎯 Resumo

**O que você aprendeu:**

✅ Como definir atributos de usuário (nome, CPF, email, etc.)
✅ Como enviar atributos junto com eventos
✅ Como identificar usuários no MCP
✅ Como usar atributos para segmentação de campanhas
✅ Melhores práticas para atributos de usuário

**Exemplo Completo:**

```kotlin
// 1. Definir atributos
val userAttributes = mapOf(
    "cpf" to "123.456.789-00",
    "nome" to "João Silva",
    "segmento" to "Premium"
)

// 2. Identificar usuário e enviar evento
EventTracker.sendAppOpenedEvent(this, userAttributes)

// 3. No MCP, criar campanha segmentada
// Rule: user.segmento === "Premium"

// 4. Personalizar payload
// "Olá {{user.nome}}, oferta exclusiva para você!"
```

---

**Pronto!** Agora seu app envia dados de usuário para o MCP, permitindo personalização e segmentação avançadas! 🚀
