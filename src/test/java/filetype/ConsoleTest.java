package filetype;

import java.io.IOException;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ConsoleTest {
    @TempDir Path dir;

    @Test void help() {
        assertEquals(0, Main.runConsole(new String[]{"--help"}));
    }

    @Test void missingPath() {
        assertEquals(2, Main.runConsole(new String[]{"--restore"}));
    }

    @Test void unknownOption() {
        assertEquals(2, Main.runConsole(new String[]{"--other"}));
    }

    @Test void extraArgument() {
        assertEquals(2, Main.runConsole(new String[]{"a", "b"}));
    }

    @Test void missingFile() {
        assertEquals(1, Main.runConsole(new String[]{dir.resolve("missing").toString()}));
    }

    @Test void restoreFromConsole() throws IOException {
        Path input = Files.writeString(dir.resolve("План 01"), "%PDF-1.6");
        String[] args = {"--restore", input.toString()};
        assertEquals(0, Main.runConsole(args));
        assertEquals(-1L, Files.mismatch(input, dir.resolve("План 01.pdf")));
        assertEquals(1, Main.runConsole(args));
    }
}
