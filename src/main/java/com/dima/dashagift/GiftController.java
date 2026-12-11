package com.dima.dashagift;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class GiftController {

    private final QuizContent quizContent;
    private final ObjectMapper objectMapper;
    private final VisitCounter visitCounter;

    public GiftController(QuizContent quizContent, ObjectMapper objectMapper, VisitCounter visitCounter) {
        this.quizContent = quizContent;
        this.objectMapper = objectMapper;
        this.visitCounter = visitCounter;
    }

    @GetMapping("/")
    public String index(Model model, HttpSession session) throws JsonProcessingException {
        long visitCount = visitCounter.registerVisit(session);
        model.addAttribute("questionsJson", objectMapper.writeValueAsString(quizContent.getQuestions()));
        model.addAttribute("timeline", quizContent.getTimeline());
        model.addAttribute("letter", quizContent.getLetter());
        model.addAttribute("visitLabel", VisitCounter.format(visitCount));
        return "index";
    }

    @GetMapping("/healthz")
    @ResponseBody
    public String health() {
        return "ok";
    }
}
