# Context Translator AI

Aplicação web desenvolvida com **Spring Boot**, **Vaadin** e **Spring AI** para tradução, resumo e revisão de textos e arquivos.

O sistema permite enviar mensagens em formato de chat, fazer upload de arquivos e usar um modelo de linguagem para processar o conteúdo com contexto.

---

## Objetivo do projeto

O **Context Translator AI** tem como objetivo auxiliar usuários na tradução e análise de textos, especialmente arquivos de estudo, documentação, anotações e textos em Markdown.

A aplicação permite:

- conversar com uma IA em formato de chat;
- enviar arquivos `.txt`, `.md` e `.pdf`;
- traduzir textos e arquivos;
- resumir conteúdos;
- revisar textos;
- preservar estrutura Markdown quando possível;
- preservar termos técnicos, comandos, classes, métodos e nomes de frameworks;
- manter memória da conversa durante a sessão;
- salvar histórico de traduções no banco de dados.

---

## Funcionalidades

### Chat com IA

A interface principal funciona como um chat. O usuário pode enviar mensagens como:

```text
Traduza este texto para português.
```

```text
Resuma o arquivo carregado.
```

```text
Revise esse conteúdo e deixe mais natural.
```

A resposta é gerada por um modelo de linguagem integrado via Spring AI.

---

### Upload de arquivos

A aplicação permite upload de arquivos:

- `.txt`
- `.md`
- `.pdf`

Após o upload, o sistema extrai o conteúdo do arquivo e o mantém como contexto para as próximas mensagens.

Exemplo de fluxo:

```text
Usuário envia arquivo
        ↓
Sistema extrai o texto
        ↓
Usuário pede tradução/resumo/revisão
        ↓
IA responde com base no conteúdo do arquivo
```

---

### Tradução contextual

A IA é instruída a traduzir de forma natural, evitando traduções literais quando elas soarem estranhas no idioma alvo.

Também há regras para preservar:

- nomes próprios;
- nomes de frameworks;
- comandos;
- classes;
- métodos;
- blocos de código;
- estrutura Markdown.

---

### Memória conversacional

A aplicação usa memória conversacional com `MessageChatMemoryAdvisor`.

Isso permite que o assistente mantenha contexto dentro da mesma conversa, por exemplo:

```text
Usuário: meu idioma alvo é português
Usuário: traduza esse arquivo
```

O sistema pode utilizar o contexto anterior para interpretar melhor o pedido.

---

### Tool Calling

O projeto utiliza ferramentas registradas no `ChatClient` por meio de classes com métodos anotados com `@Tool`.

Exemplo de uso:

- retornar regras para tradução técnica;
- orientar a IA sobre preservação de Markdown;
- orientar preservação de blocos de código e termos técnicos.

Exemplo conceitual:

```java
@Tool(description = "Returns rules for translating technical texts, code documentation and Markdown files.")
public TranslationRules getTechnicalTranslationRules() {
    return new TranslationRules(
            true,
            true,
            true,
            "Preserve Markdown, code blocks, commands, class names and framework names."
    );
}
```

---

### Structured Output

Além da resposta textual normal, o projeto também possui suporte a retorno estruturado usando DTOs.

Exemplo de DTO:

```java
public record TranslationResult(
        String sourceLanguage,
        String targetLanguage,
        String topic,
        String translatedText,
        String summarizedText
) {
}
```

Esse formato permite transformar respostas da IA em objetos Java, facilitando persistência, exibição e integração com outras partes do sistema.

---

### RAG simplificado

O projeto possui uma abordagem simplificada de **Retrieval-Augmented Generation**.

Quando um arquivo é carregado, o conteúdo pode ser dividido em trechos. Quando o usuário faz uma pergunta, o sistema recupera os trechos mais relevantes e envia esses trechos para o modelo como contexto.

Fluxo simplificado:

```text
Arquivo carregado
        ↓
Texto extraído
        ↓
Divisão em trechos
        ↓
Busca dos trechos relevantes
        ↓
Envio do contexto ao LLM
        ↓
Resposta contextualizada
```

Essa abordagem demonstra o conceito de RAG sem a necessidade inicial de um banco vetorial.

---

### Histórico de traduções

O sistema usa **Spring Data JPA** com banco **H2** para persistir histórico de traduções.

A entidade principal é `TranslationHistory`.

Campos principais:

- `id`
- `sourceLanguage`
- `targetLanguage`
- `topic`
- `originalText`
- `translatedText`
- `summarizedText`
- `status`
- `createdAt`

---

## Tecnologias utilizadas

- Java 26
- Spring Boot 4
- Spring AI
- Vaadin
- Gradle
- H2 Database
- Spring Data JPA
- Lombok
- Groq API
- Modelo Llama via endpoint compatível com OpenAI

---

## Arquitetura do projeto

Estrutura principal sugerida:

```text
src/main/java/com/joaovictor/contexttranslatorai
│
├── ContextTranslatorAiApplication.java
│
├── View
│   └── ChatView.java
│
├── Service
│   ├── ChatService.java
│   ├── FileExtractionService.java
│   ├── SimpleRagService.java
│   └── TranslationHistoryService.java
│
├── Tools
│   └── TranslationTools.java
│
├── DTOs
│   └── TranslationResult.java
│
├── Entity
│   └── TranslationHistory.java
│
├── Enums
│   └── TranslationStatus.java
│
└── Repository
    └── TranslationHistoryRepository.java
```

---

## Como rodar o projeto

### 1. Pré-requisitos

É necessário ter instalado:

- Java 26
- Gradle
- uma chave da Groq API

---

### 2. Configurar variável de ambiente

No Linux/macOS:

```bash
export GROQ_API_KEY=sua_chave_aqui
```

No Windows PowerShell:

```powershell
$env:GROQ_API_KEY="sua_chave_aqui"
```

---

### 3. Configuração do `application.yml`

Exemplo de configuração:

```yaml
spring:
  application:
    name: context-translator-ai

  ai:
    model:
      chat: openai

    openai:
      api-key: ${GROQ_API_KEY}
      base-url: https://api.groq.com/openai/v1
      chat:
        options:
          model: llama-3.1-8b-instant
          temperature: 0.2
          maxTokens: 1200

  datasource:
    url: jdbc:h2:mem:translator_db;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: ""

  h2:
    console:
      enabled: true
      path: /h2-console

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

vaadin:
  exclude-urls: /h2-console/**
```

---

### 4. Rodar a aplicação

```bash
./gradlew bootRun
```

A aplicação estará disponível em:

```text
http://localhost:8080/
```

---

## H2 Console

O console do H2 pode ser acessado em:

```text
http://localhost:8080/h2-console
```

Configurações de acesso:

```text
JDBC URL: jdbc:h2:mem:translator_db
User Name: sa
Password:
```

A senha fica vazia.

---

## Como testar

### Teste com texto

No chat, envie:

```text
Traduza para português: Once upon a time, there was a small village near the mountains.
```

---

### Teste com arquivo Markdown

Faça upload de um arquivo `.md` e depois envie:

```text
Traduza este arquivo para português.
```

Ou:

```text
Resuma este arquivo.
```

---

### Teste com PDF

Faça upload de um PDF com texto selecionável e envie:

```text
Traduza o conteúdo deste arquivo para português.
```

Observação: PDFs escaneados como imagem não são suportados nesta versão, pois exigiriam OCR.

---

## Requisitos acadêmicos atendidos

| Requisito | Implementação no projeto |
|---|---|
| Aplicação web com Spring Boot | Spring Boot + Vaadin |
| Frontend e backend | Interface em Vaadin e services Java |
| Chat com LLM | `ChatClient` do Spring AI |
| Spring AI | Integração com modelo via endpoint OpenAI-compatible da Groq |
| Tool Calling | `TranslationTools` com métodos anotados com `@Tool` |
| Structured Output | DTO `TranslationResult` usado com `.entity(...)` |
| RAG | `SimpleRagService` recuperando trechos relevantes do arquivo |
| Agent/memória | `MessageChatMemoryAdvisor` com `conversationId` |
| Persistência | H2 + JPA + `TranslationHistory` |

---
## Autor

Desenvolvido por João Victor Alves RM559726.
