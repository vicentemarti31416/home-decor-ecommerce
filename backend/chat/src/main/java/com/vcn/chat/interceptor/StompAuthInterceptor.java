package com.vcn.chat.interceptor;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.vcn.chat.repository.ChatRepository;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class StompAuthInterceptor implements ChannelInterceptor {

    private static final Pattern CHAT_DESTINATION = Pattern.compile("^(?:/app)?/chat/(\\d+)$");
    private final ChatRepository chatRepository;

    public StompAuthInterceptor(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();
        if (command == StompCommand.SUBSCRIBE || command == StompCommand.SEND) {
            checkParticipant(accessor);
        }
        return message;
    }

    private void checkParticipant(StompHeaderAccessor accessor) {
        String destination = accessor.getDestination();
        if (destination == null) {
            return;
        }
        Matcher matcher = CHAT_DESTINATION.matcher(destination);
        if (!matcher.matches()) {
            return;
        }

        Principal user = accessor.getUser();
        Long chatId = Long.valueOf(matcher.group(1));

        if (user == null || !chatRepository.existsByIdAndParticipants_Username(chatId, user.getName())) {
            throw new AccessDeniedException("Chat no encontrado");
        }
    }
}
