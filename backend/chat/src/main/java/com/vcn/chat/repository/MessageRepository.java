package com.vcn.chat.repository;

import com.vcn.chat.model.Message;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @EntityGraph(attributePaths = {"sender", "chat"})
    List<Message> findByChatIdOrderByCreatedAsc(Long chatId);
}

