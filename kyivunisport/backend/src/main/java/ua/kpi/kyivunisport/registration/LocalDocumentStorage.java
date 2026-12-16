package ua.kpi.kyivunisport.registration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Component
public class LocalDocumentStorage implements DocumentStorage {
    private static final Set<String> ALLOWED = Set.of("pdf", "jpg", "jpeg", "png");

    private final Path root;

    public LocalDocumentStorage(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Path.of(uploadDir);
    }

    @Override
    public String store(MultipartFile file, String category) {
        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (ext == null || !ALLOWED.contains(ext.toLowerCase())) {
            throw new IllegalArgumentException("Дозволені формати файлів: PDF, JPG, PNG");
        }
        String relative = category + "/" + UUID.randomUUID() + "." + ext.toLowerCase();
        Path target = root.resolve(relative);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(target.getParent());
            Files.copy(in, target);
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося зберегти файл", e);
        }
        return relative;
    }
}
