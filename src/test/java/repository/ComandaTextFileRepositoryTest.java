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

public class ComandaTextFileRepositoryTest {

    @Test
    void saveAndReloadFromTextFile() throws Exception {
        Path tempFile = Files.createTempFile("comenzi-test", ".txt");
        String fileName = tempFile.toString();

        InMemoryRepository<Produs> produseRepo = new InMemoryRepository<>();
        produseRepo.addElement(new Produs(1, "laptop", "Lenovo", 2500));
        produseRepo.addElement(new Produs(2, "telefon", "Samsung", 1500));

        TextFileRepository<Comanda> repo1 =
                new TextFileRepository<>(fileName, new ComandaFactory(produseRepo));
        repo1.clear();

        ArrayList<Produs> produse = new ArrayList<>();
        produse.add(produseRepo.getById(1));
        produse.add(produseRepo.getById(2));
        Date data = new SimpleDateFormat("yyyy-MM-dd").parse("2025-01-10");

        Comanda c = new Comanda(10, produse, data);
        repo1.addElement(c);

        TextFileRepository<Comanda> repo2 =
                new TextFileRepository<>(fileName, new ComandaFactory(produseRepo));

        assertEquals(1, repo2.size());
        Comanda fromRepo = repo2.getById(10);
        assertNotNull(fromRepo);
        assertEquals(2, fromRepo.getProduse().size());
        assertEquals(1, fromRepo.getProduse().get(0).getId());
        assertEquals(2, fromRepo.getProduse().get(1).getId());
    }
}