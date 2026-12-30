package com.dima.dashagift;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class PhotoStore {

    private static final Logger log = LoggerFactory.getLogger(PhotoStore.class);
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final Set<String> EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final Pattern ID_PATTERN = Pattern.compile("[0-9a-fA-F-]{36}");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm");

    public record StoredPhoto(Path path, String contentType) {
    }

    private final Path dir;
    private final Path metaFile;
    private final ObjectMapper objectMapper;
    private List<PhotoEntry> entries = new ArrayList<>();

    public PhotoStore(ObjectMapper objectMapper) {
        String configured = System.getenv("PHOTOS_DIR");
        this.dir = Path.of(configured == null || configured.isBlank() ? "data/photos" : configured);
        this.metaFile = this.dir.resolve("photos.json");
        this.objectMapper = objectMapper;
        load();
    }

    public synchronized List<PhotoEntry> list() {
        return List.copyOf(entries);
    }

    public synchronized int save(List<MultipartFile> files, String uploader) {
        int saved = 0;
        if (files == null) {
            return saved;
        }
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty() || file.getSize() > MAX_FILE_SIZE) {
                continue;
            }
            String extension = extension(file.getOriginalFilename());
            if (extension == null) {
                continue;
            }
            String id = UUID.randomUUID().toString();
            String filename = id + "." + extension;
            Path target = dir.resolve(filename).toAbsolutePath();
            try {
                Files.createDirectories(dir);
                file.transferTo(target);
                entries.add(0, new PhotoEntry(id, filename, uploader, LocalDateTime.now().format(DATE_FORMAT)));
                saved += 1;
            } catch (IOException e) {
                log.warn("Could not save photo {}", filename, e);
            }
        }
        if (saved > 0) {
            persist();
        }
        return saved;
    }

    public synchronized Optional<StoredPhoto> find(String id) {
        if (id == null || !ID_PATTERN.matcher(id).matches()) {
            return Optional.empty();
        }
        PhotoEntry found = entries.stream().filter(entry -> entry.id().equals(id)).findFirst().orElse(null);
        if (found == null) {
            return Optional.empty();
        }
        Path path = dir.resolve(found.filename()).toAbsolutePath();
        if (!Files.isRegularFile(path)) {
            return Optional.empty();
        }
        return Optional.of(new StoredPhoto(path, contentType(found.filename())));
    }

    public synchronized boolean delete(String id) {
        if (id == null || !ID_PATTERN.matcher(id).matches()) {
            return false;
        }
        PhotoEntry found = entries.stream().filter(entry -> entry.id().equals(id)).findFirst().orElse(null);
        if (found == null) {
            return false;
        }
        entries.remove(found);
        try {
            Files.deleteIfExists(dir.resolve(found.filename()).toAbsolutePath());
        } catch (IOException e) {
            log.warn("Could not delete photo {}", found.filename(), e);
        }
        persist();
        return true;
    }

    private void load() {
        if (!Files.isRegularFile(metaFile)) {
            return;
        }
        try {
            List<PhotoEntry> loaded = objectMapper.readValue(metaFile.toFile(), new TypeReference<>() {});
            entries = loaded == null ? new ArrayList<>() : new ArrayList<>(loaded);
        } catch (IOException e) {
            log.warn("Could not read photo metadata from {}", metaFile, e);
        }
    }

    private void persist() {
        try {
            Files.createDirectories(dir);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(metaFile.toFile(), entries);
        } catch (IOException e) {
            log.warn("Could not write photo metadata to {}", metaFile, e);
        }
    }

    private static String extension(String originalName) {
        if (originalName == null) {
            return null;
        }
        int dot = originalName.lastIndexOf('.');
        if (dot < 0 || dot == originalName.length() - 1) {
            return null;
        }
        String ext = originalName.substring(dot + 1).toLowerCase(Locale.ROOT);
        return EXTENSIONS.contains(ext) ? ext : null;
    }

    private static String contentType(String filename) {
        String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        return switch (ext) {
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            case "gif" -> "image/gif";
            default -> "image/jpeg";
        };
    }
}
