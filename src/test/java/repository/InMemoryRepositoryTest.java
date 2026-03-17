package repository;

import domain.Produs;
import exceptions.DuplicateIdException;
import exceptions.ObjectNotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryRepositoryTest {

    @Test
     void addElementStoresEntity() {
        InMemoryRepository<Produs> repo = new InMemoryRepository<>();
        Produs p = new Produs(1, "cat", "Laptop", 2000);

        repo.addElement(p);

        assertEquals(1, repo.size());
        assertEquals(p, repo.getById(1));
    }

    @Test
    void addElementWithDuplicateIdThrows() {
        InMemoryRepository<Produs> repo = new InMemoryRepository<>();
        repo.addElement(new Produs(1, "cat", "Laptop", 2000));

        assertThrows(DuplicateIdException.class, () ->
                repo.addElement(new Produs(1, "cat", "Alt", 3000)));
    }

    @Test
    void deleteNonExistingThrows() {
        InMemoryRepository<Produs> repo = new InMemoryRepository<>();

        assertThrows(ObjectNotFoundException.class, () -> repo.deleteElement(99));
    }
}
