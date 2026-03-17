package repository;

import domain.Produs;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class ProdusTextFileRepositoryTest {

    @Test
    void saveAndReloadFromFile() throws Exception {
        Path tempFile = Files.createTempFile("produse-test", ".txt");
        String fileName = tempFile.toString();

        TextFileRepository<Produs> repo1 = new TextFileRepository<>(fileName, new ProdusFactory());
        repo1.clear();

        Produs p = new Produs(1, "laptop", "Lenovo", 2500);
        repo1.addElement(p);

        assertEquals(1, repo1.size());

        TextFileRepository<Produs> repo2 = new TextFileRepository<>(fileName, new ProdusFactory());

        assertEquals(1, repo2.size());
        Produs fromRepo = repo2.getById(1);
        assertNotNull(fromRepo);
        assertEquals("Lenovo", fromRepo.getNume());
        assertEquals(2500, fromRepo.getPret());
    }
}