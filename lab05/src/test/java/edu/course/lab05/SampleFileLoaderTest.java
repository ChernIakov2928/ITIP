package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class SampleFileLoaderTest {

    @TempDir
    Path tempDir;

    private final String HEADER = "id;label;source;featureCount;status\n";

    @Test
    void loadsValidFileSuccessfully() throws IOException {
        Path file = tempDir.resolve("valid.csv");
        Files.writeString(file, HEADER + "S-101;cat;camera-1;128;READY", StandardCharsets.UTF_8);

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult result = loader.load(file);

        assertEquals(1, result.getSamples().size());
        assertEquals(0, result.getErrors().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
    }

    @Test
    void handlesCyrillicOrUnicode() throws IOException {
        Path file = tempDir.resolve("unicode.csv");
        Files.writeString(file, HEADER + "ID-Привет;Кот;Камера-1;10;NEW", StandardCharsets.UTF_8);

        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(1, result.getSamples().size());
    }

    @Test
    void catchesEmptyField() throws IOException {
        Path file = tempDir.resolve("empty.csv");
        Files.writeString(file, HEADER + "S-1; ;camera;10;READY", StandardCharsets.UTF_8);

        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(0, result.getSamples().size());
        assertEquals(1, result.getErrors().size()); // Ошибка: пустой label
    }

    @Test
    void catchesInvalidNumber() throws IOException {
        Path file = tempDir.resolve("bad_num.csv");
        Files.writeString(file, HEADER + "S-1;cat;cam;ABC;READY", StandardCharsets.UTF_8);

        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(0, result.getSamples().size());
        assertEquals(1, result.getErrors().size()); // Ошибка парсинга числа
    }

    @Test
    void catchesUnknownStatus() throws IOException {
        Path file = tempDir.resolve("bad_status.csv");
        Files.writeString(file, HEADER + "S-1;cat;cam;10;SUPER_READY", StandardCharsets.UTF_8);

        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(0, result.getSamples().size());
        assertEquals(1, result.getErrors().size()); // Ошибка Enum
    }

    @Test
    void catchesWrongColumnCount() throws IOException {
        Path file = tempDir.resolve("bad_cols.csv");
        Files.writeString(file, HEADER + "S-1;cat;cam;10", StandardCharsets.UTF_8); // Не хватает статуса

        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(0, result.getSamples().size());
        assertEquals(1, result.getErrors().size());
    }

    @Test
    void handlesMixedValidAndInvalidLines() throws IOException {
        Path file = tempDir.resolve("mixed.csv");
        Files.writeString(file, HEADER
                + "S-1;cat;cam;10;READY\n"
                + // Валидная
                "S-2;dog;cam;BAD;READY\n"
                + // Невалидная (число)
                "S-3;fox;cam;5;NEW", StandardCharsets.UTF_8); // Валидная

        LoadResult result = new SampleFileLoader().load(file);
        assertEquals(2, result.getSamples().size());
        assertEquals(1, result.getErrors().size());
    }

    @Test
    void throwsExceptionWhenFileIsMissing() {
        Path file = tempDir.resolve("does_not_exist.csv");
        SampleFileLoader loader = new SampleFileLoader();

        // Проверяем, что вылетает наше кастомное исключение
        assertThrows(DataLoadingException.class, () -> loader.load(file));
    }
}
