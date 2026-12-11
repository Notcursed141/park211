package com.dima.dashagift;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class VisitCounter {

    private static final Logger log = LoggerFactory.getLogger(VisitCounter.class);
    private static final String SESSION_KEY = "gift-visit-counted";

    private final Path file;
    private final AtomicLong total = new AtomicLong();

    public VisitCounter() {
        String configured = System.getenv("VISITS_FILE");
        this.file = Path.of(configured == null || configured.isBlank() ? "data/visits.txt" : configured);
        this.total.set(load());
    }

    public synchronized long registerVisit(HttpSession session) {
        if (session.getAttribute(SESSION_KEY) == null) {
            session.setAttribute(SESSION_KEY, Boolean.TRUE);
            long count = total.incrementAndGet();
            persist(count);
            return count;
        }
        return total.get();
    }

    public long getCount() {
        return total.get();
    }

    public static String format(long count) {
        long mod10 = count % 10;
        long mod100 = count % 100;
        String word = (mod10 == 1 && mod100 != 11) ? "раз"
                : (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) ? "раза"
                : "раз";
        return "Страницу открывали " + count + " " + word;
    }

    private long load() {
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        try {
            String raw = Files.readString(file).trim();
            return raw.isEmpty() ? 0 : Long.parseLong(raw);
        } catch (IOException | NumberFormatException e) {
            log.warn("Could not read visit counter from {}", file, e);
            return 0;
        }
    }

    private void persist(long count) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, Long.toString(count),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException e) {
            log.warn("Could not persist visit counter to {}", file, e);
        }
    }
}
