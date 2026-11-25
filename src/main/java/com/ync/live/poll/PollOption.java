package com.ync.live.poll;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PollOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long pollId;
    private String label;
    private int sortOrder;

    public static PollOption of(Long pollId, String label, int sortOrder) {
        PollOption o = new PollOption();
        o.pollId = pollId;
        o.label = label;
        o.sortOrder = sortOrder;
        return o;
    }
}
