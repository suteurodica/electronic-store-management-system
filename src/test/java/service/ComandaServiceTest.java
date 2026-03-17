package service;

import domain.Comanda;
import domain.Produs;
import org.junit.jupiter.api.Test;
import repository.InMemoryRepository;
import repository.Repository;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ComandaServiceTest {

    @Test
    void createComandaWithExistingProductsWorks() {
        // repo pentru comenzi și produse (în memorie, nu folosim fișiere la test)
        Repository<Comanda> comenziRepo = new InMemoryRepository<>();
        Repository<Produs> produseRepo = new InMemoryRepository<>();

        // adăugăm produse în repo-ul de produse
        produseRepo.addElement(new Produs(1, "laptop", "Lenovo", 2500));
        produseRepo.addElement(new Produs(2, "telefon", "Samsung", 1500));

        ComandaService service = new ComandaService(comenziRepo, produseRepo);

        List<Integer> ids = Arrays.asList(1, 2);
        Date data = new Date();

        Comanda c = service.create(100, ids, data);

        assertEquals(1, comenziRepo.size());
        assertNotNull(c);
        assertEquals(100, c.getId());
        assertEquals(2, c.getProduse().size());
        assertEquals(1, c.getProduse().get(0).getId());
        assertEquals(2, c.getProduse().get(1).getId());
    }

    @Test
    void createComandaWithNonExistingProductThrows() {
        Repository<Comanda> comenziRepo = new InMemoryRepository<>();
        Repository<Produs> produseRepo = new InMemoryRepository<>();

        // adăugăm DOAR produsul 1
        produseRepo.addElement(new Produs(1, "laptop", "Lenovo", 2500));

        ComandaService service = new ComandaService(comenziRepo, produseRepo);

        // cerem comandă cu produse 1 și 2 (2 nu există)
        List<Integer> ids = Arrays.asList(1, 2);
        Date data = new Date();

        assertThrows(RuntimeException.class,
                () -> service.create(101, ids, data));
    }

    @Test
    void createComandaWithoutProductsThrows() {
        Repository<Comanda> comenziRepo = new InMemoryRepository<>();
        Repository<Produs> produseRepo = new InMemoryRepository<>();
        ComandaService service = new ComandaService(comenziRepo, produseRepo);

        List<Integer> ids = List.of(); // listă goală
        Date data = new Date();

        assertThrows(IllegalArgumentException.class,
                () -> service.create(102, ids, data));
    }
}
