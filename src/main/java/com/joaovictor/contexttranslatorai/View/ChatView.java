package com.joaovictor.contexttranslatorai.View;

import com.joaovictor.contexttranslatorai.DTOs.TranslationResult;
import com.joaovictor.contexttranslatorai.Service.ChatService;
import com.joaovictor.contexttranslatorai.Service.FileExtractionService;
import com.joaovictor.contexttranslatorai.Service.RAGService;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.Route;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Route("")
public class ChatView extends VerticalLayout {

    private final ChatService chatService;
    private final FileExtractionService fileExtractionService;
    private final RAGService ragService;
    private String currentFileName;
    private String currentFileContent;

    private final String conversationId = UUID.randomUUID().toString();

    private final MessageList messageList = new MessageList();
    private final MessageInput messageInput = new MessageInput();

    private final List<MessageListItem> messages = new ArrayList<>();

    public ChatView(
            ChatService chatService,
            FileExtractionService fileExtractionService,
            RAGService rAGService) {
        this.chatService = chatService;
        this.fileExtractionService = fileExtractionService;
        this.ragService = rAGService;

        configureLayout();

        Upload upload = createUpload();

        add(messageList, upload, messageInput);

        configureMessages();
        configureInput();
    }

    private void configureLayout() {
        setSizeFull();
        setPadding(false);
        setSpacing(false);

        messageList.setSizeFull();
        messageInput.setWidthFull();

        expand(messageList);
    }

    private void configureMessages() {
        addAssistantMessage("Olá! Envie um texto ou arquivo e eu posso ajudar com tradução, resumo ou revisão.");
    }

    private Upload createUpload() {
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);

        upload.setAcceptedFileTypes(".txt", ".md", ".pdf");
        upload.setMaxFiles(1);
        upload.setDropLabel(new Div("Arraste um arquivo .txt, .md ou .pdf aqui"));

        upload.addSucceededListener(event -> {
            try {
                currentFileName = event.getFileName();

                currentFileContent = fileExtractionService.extractText(
                        currentFileName,
                        buffer.getInputStream()
                );

                addUserMessage("Arquivo enviado: " + currentFileName);

                addAssistantMessage("""
                Arquivo carregado com sucesso.
                Agora você pode pedir coisas como:
                - traduza este arquivo
                - resuma este arquivo
                - revise este arquivo
                """);

            } catch (Exception exception) {
                Notification.show("Erro ao processar arquivo: " + exception.getMessage());
            }
        });

        return upload;
    }

    private void configureInput() {
        messageInput.addSubmitListener(event -> {
            String userMessage = event.getValue();

            if (userMessage == null || userMessage.isBlank()) {
                return;
            }

            addUserMessage(userMessage);

            String prompt = buildPrompt(userMessage);

            TranslationResult result = chatService.chat(conversationId, prompt);

            addAssistantMessage(formatTranslationResult(result));
        });
    }

    private void addUserMessage(String text) {
        MessageListItem item = new MessageListItem(
                text,
                Instant.now(),
                "Você"
        );

        item.setUserColorIndex(1);

        messages.add(item);
        messageList.setItems(messages);
    }

    private void addAssistantMessage(String text) {
        MessageListItem item = new MessageListItem(
                text,
                Instant.now(),
                "Context Translator AI"
        );

        item.setUserColorIndex(2);

        messages.add(item);
        messageList.setItems(messages);
    }

    private String buildPrompt(String userMessage) {
        if (currentFileContent == null || currentFileContent.isBlank()) {
            return userMessage;
        }

        List<String> relevantChunks = ragService.retrieveRelevantChunks(
                currentFileContent,
                userMessage
        );

        String context = String.join("\n\n---\n\n", relevantChunks);

        return """
            Pedido do usuário:
            %s

            Arquivo atualmente carregado:
            Nome: %s

            Trechos relevantes recuperados do arquivo:
            %s

            Responda ao pedido do usuário usando os trechos recuperados acima.
            Se o usuário pedir para traduzir o arquivo inteiro e o conteúdo estiver disponível,
            traduza o conteúdo do arquivo mantendo a estrutura original.
            """.formatted(userMessage, currentFileName, context);
    }
    private String formatTranslationResult(TranslationResult result) {
        return """
            Idioma de origem: %s
            Idioma alvo: %s
            Tema: %s

            Tradução:
            %s

            Resumo:
            %s
            """.formatted(
                result.sourceLanguage(),
                result.targetLanguage(),
                result.topic(),
                result.translatedText(),
                result.summarizedText()
        );
    }
}