package com.ync.live.session;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ParticipantRepository extends JpaRepository<Participant, UUID> {

    Optional<Participant> findByIdAndSessionId(UUID id, Long sessionId);

    // 같은 참여자의 질문 등록을 한 줄로 세운다 (B3)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Participant p where p.id = :id and p.sessionId = :sessionId")
    Optional<Participant> findForQuestion(@Param("id") UUID id, @Param("sessionId") Long sessionId);

    long countBySessionId(Long sessionId);

    @Query("select count(p) > 0 from Participant p, ClassSession s where p.id = :id and s.id = p.sessionId "
            + "and s.joinCode = :code and s.status = com.ync.live.session.SessionStatus.OPEN")
    boolean existsInOpenSession(@Param("id") UUID id, @Param("code") String code);
}
