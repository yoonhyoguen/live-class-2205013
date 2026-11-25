package com.ync.live.session;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClassSessionRepository extends JpaRepository<ClassSession, Long> {

    Optional<ClassSession> findByJoinCode(String joinCode);

    boolean existsByJoinCode(String joinCode);

    List<ClassSession> findByInstructorIdOrderByIdDesc(Long instructorId);

    @Query("select s.joinCode from ClassSession s where s.id = :id and s.instructorId = :instructorId")
    Optional<String> findCodeOwnedBy(@Param("id") Long id, @Param("instructorId") Long instructorId);

    // 쓰기끼리는 동시에 가능, 수업 종료와는 겹치지 않게
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select s from ClassSession s where s.joinCode = :code")
    Optional<ClassSession> findByCodeForWrite(@Param("code") String code);

    // 참여(참여자 수 집계)와 수업 종료는 혼자 처리
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ClassSession s where s.joinCode = :code")
    Optional<ClassSession> findByCodeExclusive(@Param("code") String code);
}
