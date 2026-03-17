package util;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class IdGeneratorTest {

    @Test
    void startsFrom100WhenFileDoesNotExist() throws Exception {
        Path dir = Files.createTempDirectory("idgen");
        Path file = dir.resolve("ids.txt"); // nu există încă

        IdGenerator gen = new IdGenerator(file.toString());
        int first = gen.next();
        int second = gen.next();

        assertEquals(100, first);   // 99 + 1
        assertEquals(101, second);
    }

    @Test
    void resumesFromExistingFile() throws Exception {
        Path file = Files.createTempFile("ids-exist", ".txt");
        Files.writeString(file, "150");

        IdGenerator gen = new IdGenerator(file.toString());
        int next = gen.next();

        assertEquals(151, next);
    }
}
