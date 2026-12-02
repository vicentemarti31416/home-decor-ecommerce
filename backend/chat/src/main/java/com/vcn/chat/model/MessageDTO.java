package com.vcn.chat.model;

import lombok.Builder;

import java.time.Instant;

@Builder
public record MessageDTO(
        Long id,
        String sender,
        String message,
        Long chatId,
        String messageType,
        Instant created
) {

}
