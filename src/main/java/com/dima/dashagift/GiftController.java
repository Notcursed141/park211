package com.dima.dashagift;

import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GiftController {

    private final QuizContent quizContent;
    private final ObjectMapper objectMapper;
    private final VisitCounter visitCounter;
    private final PhotoStore photoStore;

    public GiftController(QuizContent quizContent, ObjectMapper objectMapper,
                          VisitCounter visitCounter, PhotoStore photoStore) {
        this.quizContent = quizContent;
        this.objectMapper = objectMapper;
        this.visitCounter = visitCounter;
        this.photoStore = photoStore;
    }

    @GetMapping("/")
    public String index(Model model, HttpSession session, Authentication authentication) throws JsonProcessingException {
        long visitCount = visitCounter.registerVisit(session);
        model.addAttribute("questionsJson", objectMapper.writeValueAsString(quizContent.getQuestions()));
        model.addAttribute("timeline", quizContent.getTimeline());
        model.addAttribute("letter", quizContent.getLetter());
        model.addAttribute("visitLabel", VisitCounter.format(visitCount));
        model.addAttribute("photos", photoStore.list());
        model.addAttribute("accountName", displayName(authentication));
        return "index";
    }

    @GetMapping("/photos/{id}")
    public ResponseEntity<Resource> photo(@PathVariable String id) {
        var found = photoStore.find(id);
        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        PhotoStore.StoredPhoto stored = found.get();
        Resource resource;
        try {
            resource = new UrlResource(stored.path().toUri());
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(stored.contentType()))
                .header(HttpHeaders.CACHE_CONTROL, CacheControl.noCache().getHeaderValue())
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    @PostMapping("/upload")
    public String upload(@RequestParam(value = "files", required = false) List<MultipartFile> files,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        int saved = photoStore.save(files, displayName(authentication));
        if (saved > 0) {
            redirectAttributes.addFlashAttribute("notice", saved == 1 ? "Фото сохранено" : "Фото сохранены");
            redirectAttributes.addFlashAttribute("openGallery", true);
        } else {
            redirectAttributes.addFlashAttribute("uploadError",
                    "Не получилось добавить фото. Нужны jpg, png, webp или gif до 10 мб.");
            redirectAttributes.addFlashAttribute("openGallery", true);
        }
        return "redirect:/";
    }

    @PostMapping("/photos/{id}/delete")
    public String deletePhoto(@PathVariable String id, RedirectAttributes redirectAttributes) {
        boolean deleted = photoStore.delete(id);
        redirectAttributes.addFlashAttribute("notice", deleted ? "Фото удалено" : "Фото не найдено");
        redirectAttributes.addFlashAttribute("openGallery", true);
        return "redirect:/";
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
