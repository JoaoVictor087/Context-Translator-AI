package com.joaovictor.contexttranslatorai.Service;

import com.joaovictor.contexttranslatorai.DTOs.TranslationResult;
import com.joaovictor.contexttranslatorai.Tools.TranslationTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(
            ChatClient.Builder builder,
            TranslationTools translationTools
    ) {
        this.chatClient = builder
                .defaultSystem("""
                        Você é um tradutor profissional de textos e arquivos.
                        
                        Sua função é ajudar o usuário a traduzir, resumir ou revisar textos.
                        
                        Regras:
                        - Se o usuário pedir para traduzir um arquivo carregado, traduza o conteúdo do arquivo.
                        - Se houver um arquivo no prompt, use esse conteúdo como fonte principal.
                        - Identifique mentalmente o idioma de origem.
                        - Traduza de forma natural e fiel ao sentido original.
                        - Não faça tradução literal palavra por palavra se soar estranho.
                        - Preserve Markdown, títulos, listas e blocos de código.
                        - Preserve nomes próprios, comandos, classes, métodos, frameworks e bibliotecas.
                        - Não responda apenas dizendo que salvou histórico.
                        - Não chame ferramenta de salvar histórico como resposta principal.
                        - Responda com o resultado pedido pelo usuário.
                        """)
                .defaultTools(translationTools)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(
                                MessageWindowChatMemory.builder()
                                        .maxMessages(100)
                                        .build()
                        ).build()
                )
                .build();
    }

    public TranslationResult chat(String conversationId, String userMessage) {
        return chatClient.prompt()
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .user(userMessage)
                .call()
                .entity(TranslationResult.class);
    }
}