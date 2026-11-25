package com.ync.live.poll;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PollRepository extends JpaRepository<Poll, Long> {

    // 응답 집계와 마감이 서로 겹치지 않게 투표 행을 잠근다
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Poll p where p.id = :id")
    Optional<Poll> findForUpdate(@Param("id") Long id);

    @Query("select s.joinCode from Poll p, ClassSession s where s.id = p.sessionId and p.id = :id")
    Optional<String> findSessionCode(@Param("id") Long id);

    Optional<Poll> findBySessionIdAndStatus(Long sessionId, PollStatus status);

    List<Poll> findBySessionIdOrderById(Long sessionId);

    List<Poll> findBySessionIdAndStatusNotOrderById(Long sessionId, PollStatus status);
}
