package filetype;

import java.io.IOException;
import java.nio.file.*;
import java.util.zip.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class RecoveryTest {
    @TempDir Path dir;
    private Detector detector;
    private Recovery service;
    private Path file;

    @BeforeEach void setup() throws IOException {
        detector = new Detector();
        service = new Recovery(detector);
        file = dir.resolve("Мой файл");
    }

    @ParameterizedTest
    @CsvSource({"RIFF1234WAVE,wav","RIFFabcdWEBP,webp","RIFF9999AVI,avi",
            "GIF87a,gif","GIF89a,gif","%PDF-1.7,pdf","fLaC,flac"})
    void headers(String data, String type) throws IOException {
        Files.writeString(file, data + " ");
        assertEquals(type, detector.detect(file));
    }

    @Test void unsignedBytes() throws IOException {
        Files.write(file, new byte[]{-1,-40,-1});
        assertEquals("jpg", detector.detect(file));
    }

    @Test void offset() throws IOException {
        Files.writeString(file, "x".repeat(257) + "ustar ");
        assertEquals("tar", detector.detect(file));
    }

    @ParameterizedTest
    @CsvSource({"word/document.xml,docx","xl/workbook.xml,xlsx",
            "ppt/presentation.xml,pptx","example.txt,zip"})
    void containers(String name, String expected) throws IOException {
        try (var out = new ZipOutputStream(Files.newOutputStream(file))) {
            out.putNextEntry(new ZipEntry("[Content_Types].xml"));
            out.putNextEntry(new ZipEntry(name));
        }
        assertEquals(expected, detector.detect(file));
    }

    @Test void brokenZip() throws IOException {
        Files.write(file, new byte[]{80,75,3,4});
        assertThrows(IOException.class, () -> detector.detect(file));
    }

    @Test void empty() throws IOException {
        Files.createFile(file);
        assertThrows(IOException.class, () -> detector.detect(file));
    }

    @Test void truncated() throws IOException {
        Files.writeString(file, "GIF89");
        assertThrows(IOException.class, () -> service.process(file,true));
        assertFalse(Files.exists(dir.resolve("Мой файл.gif")));
    }

    @Test void missing() {
        assertThrows(IOException.class, () -> detector.detect(file));
    }

    @Test void directory() {
        assertThrows(IOException.class, () -> detector.detect(dir));
    }

    @Test void preserveOriginal() throws IOException {
        Files.writeString(file, "%PDF-1.4");
        Path result = dir.resolve("Мой файл.pdf");
        service.process(file,false);
        assertFalse(Files.exists(result));
        service.process(file,true);
        assertArrayEquals(Files.readAllBytes(file), Files.readAllBytes(result));
    }

    @Test void collision() throws IOException {
        Files.writeString(file, "GIF89a");
        Path result = Files.writeString(dir.resolve("Мой файл.gif"), "old");
        assertThrows(IOException.class, () -> service.process(file,true));
        assertEquals("old", Files.readString(result));
    }

    @Test void existingSuffix() throws IOException {
        Path pdf = Files.writeString(dir.resolve("A.PDF"), "%PDF-1.5");
        assertTrue(service.process(pdf,true).contains("уже"));
        assertFalse(Files.exists(dir.resolve("A.PDF.pdf")));
    }
}
