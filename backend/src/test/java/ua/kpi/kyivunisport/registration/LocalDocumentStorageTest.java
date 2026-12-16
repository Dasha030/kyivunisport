package ua.kpi.kyivunisport.registration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalDocumentStorageTest {
    @TempDir
    Path root;

    @Test
    void storesAllowedFileUnderCategory() throws Exception {
        LocalDocumentStorage storage = new LocalDocumentStorage(root.toString());
        MockMultipartFile file = new MockMultipartFile("file", "dovidka.pdf", "application/pdf", "pdf-bytes".getBytes());

        String relative = storage.store(file, "medical");

        assertThat(relative).startsWith("medical/").endsWith(".pdf");
        assertThat(Files.readString(root.resolve(relative))).isEqualTo("pdf-bytes");
    }

    @Test
    void executableFilesAreRejected() {
        LocalDocumentStorage storage = new LocalDocumentStorage(root.toString());
        MockMultipartFile file = new MockMultipartFile("file", "virus.exe", "application/octet-stream", new byte[]{1});

        assertThatThrownBy(() -> storage.store(file, "medical")).isInstanceOf(IllegalArgumentException.class);
    }
}
