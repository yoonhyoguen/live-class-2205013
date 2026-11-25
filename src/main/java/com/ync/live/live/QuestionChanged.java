package com.ync.live.live;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ync.live.question.QuestionDto;

public record QuestionChanged(@JsonIgnore String code, String type, QuestionDto question) {
}
