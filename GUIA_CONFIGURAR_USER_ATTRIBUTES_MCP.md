# 🔧 Guia: Configurar User Attributes no MCP

Este guia explica passo a passo como configurar User Attributes (atributos de usuário) no Salesforce Marketing Cloud Personalization para que os dados enviados pelo app Android apareçam no perfil do usuário.

---

## ⚠️ IMPORTANTE

No Android SDK do Evergage/MCP, os atributos de usuário **NÃO são enviados automaticamente** apenas com o código do app. Você precisa:

1. **Configurar os atributos no MCP Catalog** primeiro
2. **Mapear os campos** entre o app e o MCP
3. **Enriquecer o perfil** através de eventos ou integração de dados

---

## 📋 Passo a Passo: Configuração no MCP

### PASSO 1: Acessar o Catalog

1. Faça login no MCP: https://app.evergage.com
2. Navegue para: **Catalog → User Attributes**
3. Clique em **"Add User Attribute"**

### PASSO 2: Criar Atributos de Usuário

Para cada atributo que você quer rastrear, crie um User Attribute no MCP:

#### Atributo 1: Nome

- **Attribute Name**: `nome`
- **Display Name**: `Nome`
- **Data Type**: `String`
- **Description**: `Nome completo do usuário`
- Clique em **"Save"**

#### Atributo 2: CPF

- **Attribute Name**: `cpf`
- **Display Name**: `CPF`
- **Data Type**: `String`
- **Description**: `CPF do usuário (usado como ID)`
- Clique em **"Save"**

#### Atributo 3: Email

- **Attribute Name**: `emailAddress`
- **Display Name**: `Email`
- **Data Type**: `String`
- **Description**: `Email do usuário`
- Clique em **"Save"**

#### Atributo 4: Telefone

- **Attribute Name**: `telefone`
- **Display Name**: `Telefone`
- **Data Type**: `String`
- **Description**: `Telefone do usuário`
- Clique em **"Save"**

#### Atributo 5: Segmento

- **Attribute Name**: `segmento`
- **Display Name**: `Segmento`
- **Data Type**: `String`
- **Description**: `Segmento do cliente (Premium, VIP, Regular, etc.)`
- Clique em **"Save"**

#### Atributo 6: Data de Cadastro

- **Attribute Name**: `dataCadastro`
- **Display Name**: `Data de Cadastro`
- **Data Type**: `String` ou `Date`
- **Description**: `Data de cadastro do usuário`
- Clique em **"Save"**

---

## 📊 PASSO 3: Enriquecer o Perfil do Usuário

Existem 3 formas de popular estes atributos:

### Opção 1: Integração de Dados (Recomendado)

Envie os dados de usuário para o MCP via API ou integração:

1. Acesse **Catalog → Imports**
2. Configure uma integração com seu sistema de CRM/Database
3. Mapeie os campos do seu sistema para os User Attributes do MCP

**Exemplo de CSV para import:**
```csv
userId,nome,cpf,emailAddress,telefone,segmento,dataCadastro
123.456.789-00,João Silva,123.456.789-00,joao.silva@example.com,(11) 98765-4321,Premium,2024-01-15
```

### Opção 2: Event Mapper (Mapear através de eventos)

Configure um Event Mapper para extrair atributos dos eventos enviados pelo app:

1. Acesse **Configuration → Event Mappings**
2. Crie um novo Event Mapping
3. **Source Event**: `AppOpened` (ou qualquer evento que você envie)
4. **Map to**: `User Attribute Update`
5. Configure os mapeamentos:

| Event Field | → | User Attribute |
|-------------|---|----------------|
| `event.nome` | → | `user.nome` |
| `event.cpf` | → | `user.cpf` |
| `event.emailAddress` | → | `user.emailAddress` |
| `event.telefone` | → | `user.telefone` |
| `event.segmento` | → | `user.segmento` |
| `event.dataCadastro` | → | `user.dataCadastro` |

### Opção 3: Serverside API

Use a API do MCP para enviar atributos programaticamente:

```bash
POST https://api.evergage.com/api/dataset/{DATASET}/event

{
  "userId": "123.456.789-00",
  "action": "UpdateUserProfile",
  "user": {
    "attributes": {
      "nome": "João Silva",
      "cpf": "123.456.789-00",
      "emailAddress": "joao.silva@example.com",
      "telefone": "(11) 98765-4321",
      "segmento": "Premium",
      "dataCadastro": "2024-01-15"
    }
  }
}
```

---

## 🧪 PASSO 4: Testar e Verificar

### 1. Execute o App

```bash
./gradlew assembleDebug
# Instale e abra o app
```

### 2. Verifique os Logs

O app vai logar o userId e os atributos:

```
EventTracker: 👤 Definindo atributos do usuário:
EventTracker:    User ID: 123.456.789-00
EventTracker:    📝 Atributos que serão capturados pelo MCP:
EventTracker:       nome = João Silva
EventTracker:       cpf = 123.456.789-00
EventTracker:       emailAddress = joao.silva@example.com
EventTracker:       telefone = (11) 98765-4321
EventTracker:       segmento = Premium
EventTracker:       dataCadastro = 2024-01-15
EventTracker: ✅ Usuário identificado: 123.456.789-00
EventTracker: 📝 Total de 6 atributos registrados
EventTracker:
EventTracker: 📋 IMPORTANTE:
EventTracker:    Para que estes atributos apareçam no MCP:
EventTracker:    1. Configure User Attributes no MCP Catalog
EventTracker:    2. Use o mesmo nome dos campos (nome, cpf, emailAddress, etc.)
EventTracker:    3. O MCP vai enriquecer o perfil automaticamente
EventTracker:    4. Ou envie um evento customizado para mapear os atributos
```

### 3. Verifique no MCP

1. Acesse **Audiences → User Profiles**
2. Busque pelo userId: `123.456.789-00`
3. Verifique se o usuário foi identificado
4. Depois de configurar o enriquecimento (Opção 1, 2 ou 3), verifique se os atributos aparecem no perfil

---

## 🎯 Exemplo Completo: Event Mapper

Aqui está um exemplo completo de como configurar um Event Mapper no MCP:

### 1. Criar Event Mapping

1. Acesse **Configuration → Event API Mappings**
2. Clique em **"New Mapping"**
3. **Mapping Name**: `UpdateUserAttributesFromEvents`
4. **Description**: `Extrai atributos de usuário dos eventos do app`

### 2. Configurar Source Event

- **Event Type**: `All Events` ou selecione eventos específicos como `AppOpened`, `ScreenView_Home`
- **Condition**: (opcional) Configure uma condição se necessário

### 3. Configurar Target

- **Target Type**: `User Attribute`
- **Update Strategy**: `Merge` (vai mesclar novos valores com existentes)

### 4. Field Mappings

Adicione cada mapeamento:

```javascript
// Mapeamento 1: Nome
Source: event.attributes.nome
Target: user.attributes.nome

// Mapeamento 2: CPF
Source: event.attributes.cpf
Target: user.attributes.cpf

// Mapeamento 3: Email
Source: event.attributes.emailAddress
Target: user.attributes.emailAddress

// Mapeamento 4: Telefone
Source: event.attributes.telefone
Target: user.attributes.telefone

// Mapeamento 5: Segmento
Source: event.attributes.segmento
Target: user.attributes.segmento

// Mapeamento 6: Data de Cadastro
Source: event.attributes.dataCadastro
Target: user.attributes.dataCadastro
```

### 5. Ativar o Mapping

- **Status**: `Active` ✅
- Clique em **"Save"**

---

## 🔍 Troubleshooting

### ❌ Atributos não aparecem no perfil do usuário

**Checklist:**

1. ✅ User Attributes foram criados no MCP Catalog?
2. ✅ Os nomes dos atributos estão **exatamente iguais** no app e no MCP?
3. ✅ Event Mapper está ativo e configurado corretamente?
4. ✅ O userId está sendo enviado corretamente? (`setUserId()`)
5. ✅ Os eventos estão chegando no MCP? (verifique em Event Stream)

### ❌ Erro: "User not found"

- O userId pode não estar sendo enviado corretamente
- Verifique os logs do app:
  ```
  EventTracker:    User ID: 123.456.789-00
  ```
- Certifique-se de que `setUserId()` está sendo chamado antes dos eventos

### ⚠️ Atributos aparecem mas não atualizam

- Verifique a **Update Strategy** no Event Mapper
- Use `Merge` para mesclar valores ou `Replace` para substituir

---

## 📊 Usando Atributos para Segmentação

Depois de configurados, use os atributos em campanhas:

### Exemplo 1: Segmentar por Segmento

```javascript
// Campaign Rule
user.segmento === "Premium"
```

### Exemplo 2: Segmentar por Data de Cadastro

```javascript
// Usuários cadastrados há mais de 30 dias
var cadastro = new Date(user.dataCadastro);
var hoje = new Date();
var diasDesde = (hoje - cadastro) / (1000 * 60 * 60 * 24);
diasDesde > 30
```

### Exemplo 3: Personalizar Conteúdo

```json
{
  "titulo": "Olá {{user.nome}}!",
  "mensagem": "Como cliente {{user.segmento}}, você tem benefícios exclusivos!",
  "desconto": "{{user.segmento === 'Premium' ? '40%' : '20%'}}"
}
```

---

## 💡 Melhores Práticas

### ✅ Fazer:

1. **Sempre criar os User Attributes no MCP Catalog primeiro**
2. **Usar nomes consistentes** entre app e MCP
3. **Enviar userId em todos os eventos** após login
4. **Validar dados antes de enviar** (CPF formatado, email válido, etc.)
5. **Usar Event Mapper** para automação

### ❌ Evitar:

1. **Não criar atributos dinamicamente** - configure sempre no Catalog primeiro
2. **Não usar nomes diferentes** entre app e MCP
3. **Não enviar atributos sem identificar o usuário** (userId obrigatório)
4. **Não esperar que atributos apareçam instantaneamente** - pode levar alguns minutos

---

## 📚 Referências

- [Documentação Oficial - User Attributes](https://developer.salesforce.com/docs/marketing/personalization/guide/user-attributes.html)
- [Documentação Oficial - Event Mappings](https://developer.salesforce.com/docs/marketing/personalization/guide/event-mappings.html)
- [API Reference - User Profile Update](https://developer.salesforce.com/docs/marketing/personalization/references/rest-api/user-profile-update.html)
- [Código - EventTracker.kt](app/src/main/java/com/example/poc_mcp/utils/EventTracker.kt)
- [Código - MainActivity.kt](app/src/main/java/com/example/poc_mcp/MainActivity.kt)

---

## 🎯 Resumo

**O que você precisa fazer:**

1. ✅ **Criar User Attributes no MCP Catalog**
   - Nome, CPF, emailAddress, telefone, segmento, dataCadastro

2. ✅ **Configurar Event Mapper (Opção 2)**
   - Mapear campos dos eventos para User Attributes
   - Ativar o mapping

3. ✅ **OU configurar Data Integration (Opção 1)**
   - Importar dados de CRM/Database
   - Manter dados sincronizados

4. ✅ **Testar no app**
   - Abrir o app
   - Verificar logs
   - Confirmar no MCP User Profiles

5. ✅ **Usar para segmentação**
   - Criar campanhas segmentadas
   - Personalizar conteúdo

---

**Pronto!** Agora seus atributos de usuário vão aparecer no MCP e você pode usá-los para personalização e segmentação! 🚀
