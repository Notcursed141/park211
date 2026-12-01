package com.dima.dashagift;

import java.util.List;

public record QuizQuestion(
        String question,
        List<String> options,
        String correctAnswer,
        String memory
) {
}
