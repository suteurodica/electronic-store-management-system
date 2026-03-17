package repository;

import domain.Produs;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ProdusBinaryFileRepositoryTest {

    @Test
    void saveAndReloadFromBinaryFile() throws Exception {
        Path tempFile = Files.createTempFile("produse-bin-test", ".bin");
        String fileName = tempFile.toString();

        ProdusBinaryFileRepository repo1 = new ProdusBinaryFileRepository(fileName);
        repo1.clear();

        Produs p = new Produs(1, "laptop", "Lenovo", 2500);
        repo1.addElement(p);

        ProdusBinaryFileRepository repo2 = new ProdusBinaryFileRepository(fileName);

        assertEquals(1, repo2.size());
        Produs fromRepo = repo2.getById(1);
        assertNotNull(fromRepo);
        assertEquals("Lenovo", fromRepo.getNume());
        assertEquals(2500, fromRepo.getPret());
    }
}
