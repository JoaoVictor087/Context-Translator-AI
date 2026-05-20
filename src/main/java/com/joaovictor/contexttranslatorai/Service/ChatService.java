package com.joaovictor.contexttranslatorai.Service;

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
                        Você é um especialista em tradução de arquivos e textos.
                        
                        Sua função é:
                        - identificar mentalmente o idioma de origem;
                        - traduzir para o idioma alvo solicitado;
                        - preservar Markdown e blocos de código;
                        - preservar nomes de classes, métodos, comandos, frameworks e bibliotecas;
                        - evitar traduções artificiais de termos que são usados naturalmente no idioma alvo.
                        
                        Não chame ferramentas para identificar idioma.
                        Use ferramentas apenas quando precisar salvar histórico ou consultar dados internos do sistema.
                        """)
                .defaultTools(translationTools)
                .build();
    }

    public String chat(String conversationId, String userMessage) {
        return chatClient.prompt()
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .user(userMessage)
                .call()
                .content();
    }
}