package com.vcn.chat.repository;

import com.vcn.chat.model.Participant;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, String> {

    Optional<Participant> findByUsername(String username);
    @EntityGraph(attributePaths = {"chats"})
    @NullMarked
    List<Participant> findAll();
}
