package com.ync.live.question;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    String DTO = "select new com.ync.live.question.QuestionDto("
            + "q.id, q.content, q.answer, q.upvotes, q.status, p.nickname, q.revision) "
            + "from Question q join q.participant p ";

    @Query(DTO + "where q.id = :id")
    QuestionDto findDto(@Param("id") Long id);

    @Query(DTO + "where q.sessionId = :sessionId and q.status <> com.ync.live.question.QuestionStatus.HIDDEN")
    List<QuestionDto> findVisible(@Param("sessionId") Long sessionId);

    @Query(DTO + "where q.sessionId = :sessionId")
    List<QuestionDto> findAllOf(@Param("sessionId") Long sessionId);

    @Query("select s.joinCode from Question q, ClassSession s where s.id = q.sessionId and q.id = :id")
    Optional<String> findSessionCode(@Param("id") Long id);

    boolean existsByParticipantIdAndCreatedAtAfter(UUID participantId, Instant time);

    @Query(value = """
            SELECT v.question_id FROM question_vote v
            JOIN question q ON q.id = v.question_id
            WHERE q.session_id = :sessionId AND v.participant_id = :pid""", nativeQuery = true)
    List<Long> findVotedIds(@Param("sessionId") Long sessionId, @Param("pid") UUID pid);

    // B4. 이미 공감했으면 0
    @Modifying
    @Query(value = """
            INSERT INTO question_vote (question_id, participant_id, created_at)
            VALUES (:qid, :pid, now())
            ON CONFLICT DO NOTHING""", nativeQuery = true)
    int insertVote(@Param("qid") Long qid, @Param("pid") UUID pid);

    @Modifying(clearAutomatically = true)
    @Query("update Question q set q.upvotes = q.upvotes + 1, q.revision = q.revision + 1 "
            + "where q.id = :id and q.status <> com.ync.live.question.QuestionStatus.HIDDEN")
    int incrementUpvotes(@Param("id") Long id);

    @Modifying(clearAutomatically = true)
    @Query("update Question q set q.status = com.ync.live.question.QuestionStatus.ANSWERED, "
            + "q.answer = :answer, q.answeredAt = :now, q.revision = q.revision + 1 "
            + "where q.id = :id and q.status = com.ync.live.question.QuestionStatus.OPEN")
    int markAnswered(@Param("id") Long id, @Param("answer") String answer, @Param("now") Instant now);

    @Modifying(clearAutomatically = true)
    @Query("update Question q set q.status = com.ync.live.question.QuestionStatus.HIDDEN, "
            + "q.revision = q.revision + 1 "
            + "where q.id = :id and q.status <> com.ync.live.question.QuestionStatus.HIDDEN")
    int markHidden(@Param("id") Long id);
}
