package com.vcn.chat.Service;

import com.vcn.chat.exception.NotFoundException;
import com.vcn.chat.model.*;
import com.vcn.chat.model.Message;
import com.vcn.chat.model.MessageDTO;
import com.vcn.chat.repository.ChatRepository;
import com.vcn.chat.repository.MessageRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class MessageServiceImpl implements com.vcn.chat.Service.MessageService {

    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final ParticipantService participantService;
    private final ChatService chatService;

    public MessageServiceImpl(MessageRepository messageRepository, ChatRepository chatRepository, ParticipantService participantService, ChatService chatService) {
        this.messageRepository = messageRepository;
        this.chatRepository = chatRepository;
        this.participantService = participantService;
        this.chatService = chatService;
    }

    @Override
    public List<MessageDTO> findAllById(Long chatId, Jwt jwt) {
        Chat chatDB = chatRepository
                .findById(chatId)
                .orElseThrow(() -> new NotFoundException("Chat no encontrado"));
        boolean isParticipant = chatDB.getParticipants()
                .stream()
                .anyMatch(participant -> participant.getUsername().equals(jwt.getSubject()));
        if (!isParticipant) throw new NotFoundException("Chat no encontrado");
        return listMessageToListMessageDTO(messageRepository.findByChatIdOrderByCreatedAsc(chatId));
    }

    @Override
    public Message save(Message message) {
        return messageRepository.save(message);
    }

    @Override
    public Message messageDTOToMessage(MessageDTO messageDTO) {
        Participant senderDB = participantService.findByUsername(messageDTO.sender());
        Chat chatDB = chatService.findById(messageDTO.chatId());
        return Message.builder()
                .id(null)
                .sender(senderDB)
                .message(messageDTO.message())
                .chat(chatDB)
                .created(null)
                .messageType(MessageType.valueOf(messageDTO.messageType()))
                .build();
    }

    @Override
    public List<MessageDTO> listMessageToListMessageDTO(List<Message> messages) {
        return messages.stream().map(this::messageToMessageDTO).toList();
    }

    @Override
    public MessageDTO messageToMessageDTO(Message message) {
        return MessageDTO
                .builder()
                .id(message.getId())
                .sender(message.getSender().getUsername())
                .message(message.getMessage())
                .chatId(message.getChat().getId())
                .messageType(message.getMessageType().toString())
                .created(message.getCreated())
                .build();
    }

    @Override
    @Transactional
    public MessageDTO updateAndSaveMessageDTO(String chatId, MessageDTO messageDTO, Principal principal) {
        Chat chatDB = chatRepository
                .findById(Long.valueOf(chatId))
                .orElseThrow(() -> new NotFoundException("Chat no encontrado"));
        boolean isParticipant = chatDB
                .getParticipants()
                .stream()
                .anyMatch(participant -> participant.getUsername().equals(principal.getName()));
        if(!isParticipant) throw new NotFoundException("Chat no encontrado");
        MessageDTO messageDTOUpdated = MessageDTO
                .builder()
                .id(null)
                .sender(principal.getName())
                .message(messageDTO.message())
                .chatId(Long.valueOf(chatId))
                .messageType(messageDTO.messageType())
                .created(Instant.now())
                .build();
        return messageToMessageDTO(messageRepository.save(messageDTOToMessage(messageDTOUpdated)));
    }
}
