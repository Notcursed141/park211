package com.dima.dashagift;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GiftController {

    private final QuizContent quizContent;
    private final ObjectMapper objectMapper;

    public GiftController(QuizContent quizContent, ObjectMapper objectMapper) {
        this.quizContent = quizContent;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/")
    public String index(Model model) throws JsonProcessingException {
        model.addAttribute("questionsJson", objectMapper.writeValueAsString(quizContent.getQuestions()));
        model.addAttribute("timeline", quizContent.getTimeline());
        model.addAttribute("letter", quizContent.getLetter());
        return "index";
    }
}
