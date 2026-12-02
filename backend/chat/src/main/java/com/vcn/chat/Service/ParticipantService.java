package com.vcn.chat.Service;

import com.vcn.chat.model.Participant;
import com.vcn.chat.model.ParticipantDTO;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

public interface ParticipantService {

    List<ParticipantDTO> findAll(Jwt jwt);
    Participant findByUsername(String username);
    Participant save(Participant participant);
}
