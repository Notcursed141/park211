package com.dima.dashagift;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class GiftController {

    private static final ZoneId MOSCOW = ZoneId.of("Europe/Moscow");
    private static final ZonedDateTime NEW_YEAR_START =
            ZonedDateTime.of(2027, 1, 1, 0, 0, 0, 0, MOSCOW);

    private final QuizContent quizContent;
    private final ObjectMapper objectMapper;
    private final VisitCounter visitCounter;

    public GiftController(QuizContent quizContent, ObjectMapper objectMapper, VisitCounter visitCounter) {
        this.quizContent = quizContent;
        this.objectMapper = objectMapper;
        this.visitCounter = visitCounter;
    }

    @GetMapping("/")
    public String index(Model model, HttpSession session, Authentication authentication) throws JsonProcessingException {
        long visitCount = visitCounter.registerVisit(session);
        model.addAttribute("questionsJson", objectMapper.writeValueAsString(quizContent.getQuestions()));
        model.addAttribute("timeline", quizContent.getTimeline());
        model.addAttribute("letter", quizContent.getLetter());
        model.addAttribute("visitLabel", VisitCounter.format(visitCount));
        model.addAttribute("accountName", displayName(authentication));
        model.addAttribute("newYearReady", isNewYearOpen());
        return "index";
    }

    @GetMapping("/newyear")
    public String newYear(Model model, Authentication authentication) {
        if (!isNewYearOpen()) {
            return "redirect:/";
        }
        model.addAttribute("accountName", displayName(authentication));
        return "newyear";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/healthz")
    @ResponseBody
    public String health() {
        return "ok";
    }

    private static boolean isNewYearOpen() {
        return !ZonedDateTime.now(MOSCOW).isBefore(NEW_YEAR_START);
    }

    private static String displayName(Authentication authentication) {
        if (authentication == null) {
            return "";
        }
        return switch (authentication.getName()) {
            case "dewnlll" -> "Котёнок";
            case "boss" -> "Админ";
            default -> authentication.getName();
        };
    }
}
