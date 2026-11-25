package com.ync.live.poll;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PollOptionRepository extends JpaRepository<PollOption, Long> {

    boolean existsByIdAndPollId(Long id, Long pollId);

    // B5. 이미 응답했으면 0
    @Modifying
    @Query(value = """
            INSERT INTO poll_answer (poll_id, participant_id, option_id, answered_at)
            VALUES (:pollId, :pid, :optionId, now())
            ON CONFLICT DO NOTHING""", nativeQuery = true)
    int insertAnswer(@Param("pollId") Long pollId, @Param("pid") UUID pid, @Param("optionId") Long optionId);

    // B7. 0표 선택지도 나오도록 LEFT JOIN
    @Query(value = """
            SELECT o.id AS id, o.poll_id AS pollId, o.label AS label, count(a.participant_id) AS votes
            FROM poll_option o
            LEFT JOIN poll_answer a ON a.option_id = o.id
            WHERE o.poll_id IN (:pollIds)
            GROUP BY o.id
            ORDER BY o.poll_id, o.sort_order""", nativeQuery = true)
    List<OptionVotes> countVotes(@Param("pollIds") Collection<Long> pollIds);

    @Query(value = """
            SELECT a.poll_id FROM poll_answer a
            JOIN poll p ON p.id = a.poll_id
            WHERE p.session_id = :sessionId AND a.participant_id = :pid""", nativeQuery = true)
    List<Long> findAnsweredPollIds(@Param("sessionId") Long sessionId, @Param("pid") UUID pid);

    interface OptionVotes {
        Long getId();

        Long getPollId();

        String getLabel();

        long getVotes();
    }
}
