package com.joaovictor.contexttranslatorai.View;


import com.joaovictor.contexttranslatorai.Service.ChatService;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Route("")
public class ChatView extends VerticalLayout {

    private final ChatService translationService;

    private final MessageList messageList = new MessageList();
    private final MessageInput messageInput = new MessageInput();
    private final String conversationId = UUID.randomUUID().toString();
    private final List<MessageListItem> messages = new ArrayList<>();

    public ChatView(ChatService translationService) {
        this.translationService = translationService;

        configureLayout();
        configureMessages();
        configureInput();

        add(messageList, messageInput);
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
        MessageListItem welcomeMessage = new MessageListItem(
                "Olá! Envie um texto e eu posso ajudar com tradução, resumo ou revisão.",
                Instant.now(),
                "Context Translator AI"
        );

        welcomeMessage.setUserColorIndex(2);

        messages.add(welcomeMessage);
        messageList.setItems(messages);
    }

    private void configureInput() {
        messageInput.addSubmitListener(event -> {
            String userMessage = event.getValue();

            addUserMessage(userMessage);

            String assistantResponse = translationService.chat(conversationId, userMessage);

            addAssistantMessage(assistantResponse);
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
}