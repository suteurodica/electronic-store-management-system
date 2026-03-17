package repository;

import domain.Comanda;
import domain.Produs;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class ComandaBinaryFileRepositoryTest {

    @Test
    void saveAndReloadFromBinaryFile() throws Exception {
        Path tempFile = Files.createTempFile("comenzi-bin-test", ".bin");
        String fileName = tempFile.toString();

        ComandaBinaryFileRepository repo1 = new ComandaBinaryFileRepository(fileName);
        repo1.clear();

        ArrayList<Produs> produse = new ArrayList<>();
        produse.add(new Produs(1, "laptop", "Lenovo", 2500));
        produse.add(new Produs(2, "telefon", "Samsung", 1500));
        Date data = new SimpleDateFormat("yyyy-MM-dd").parse("2025-01-10");

        Comanda c = new Comanda(20, produse, data);
        repo1.addElement(c);

        ComandaBinaryFileRepository repo2 = new ComandaBinaryFileRepository(fileName);

        assertEquals(1, repo2.size());
        Comanda fromRepo = repo2.getById(20);
        assertNotNull(fromRepo);
        assertEquals(2, fromRepo.getProduse().size());
    }
}
