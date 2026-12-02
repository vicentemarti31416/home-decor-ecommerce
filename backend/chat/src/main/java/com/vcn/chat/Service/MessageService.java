package com.vcn.chat.Service;

import com.vcn.chat.model.Message;
import com.vcn.chat.model.MessageDTO;
import org.springframework.security.oauth2.jwt.Jwt;

import java.security.Principal;
import java.util.List;

public interface MessageService {

    List<MessageDTO> findAllById(Long chatId, Jwt jwt);
    Message save(Message message);
    Message messageDTOToMessage(MessageDTO messageDTO);
    List<MessageDTO> listMessageToListMessageDTO(List<Message> messages);
    MessageDTO messageToMessageDTO(Message message);
    MessageDTO updateAndSaveMessageDTO(String chatId, MessageDTO messageDTO, Principal principal);

}
