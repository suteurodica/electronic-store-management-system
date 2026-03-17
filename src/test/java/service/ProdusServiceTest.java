package service;

import domain.Produs;
import org.junit.jupiter.api.Test;
import repository.InMemoryRepository;

import static org.junit.jupiter.api.Assertions.*;

public class ProdusServiceTest {

    @Test
    void createValidProdusWorks() {
        InMemoryRepository<Produs> repo = new InMemoryRepository<>();
        ProdusService service = new ProdusService(repo);

        Produs p = new Produs(1, "laptop", "Lenovo", 2500);
        service.create(p);

        assertEquals(1, repo.size());
        Produs fromRepo = repo.getById(1);
        assertNotNull(fromRepo);
        assertEquals("Lenovo", fromRepo.getNume());
        assertEquals(2500, fromRepo.getPret());
    }

    @Test
    void createInvalidProdusThrows() {
        InMemoryRepository<Produs> repo = new InMemoryRepository<>();
        ProdusService service = new ProdusService(repo);

        // nume gol + preț negativ => ar trebui să arunce IllegalArgumentException
        Produs invalid = new Produs(1, "laptop", "", -10);

        assertThrows(IllegalArgumentException.class, () -> service.create(invalid));
    }

    @Test
    void updateProdusChangesData() {
        InMemoryRepository<Produs> repo = new InMemoryRepository<>();
        ProdusService service = new ProdusService(repo);

        Produs p = new Produs(1, "laptop", "Lenovo", 2500);
        service.create(p);

        Produs updated = new Produs(1, "laptop", "Lenovo", 3000);
        service.update(updated);   // dacă la tine metoda se numește altfel, schimbă aici

        Produs fromRepo = repo.getById(1);
        assertEquals(3000, fromRepo.getPret());
    }
}
