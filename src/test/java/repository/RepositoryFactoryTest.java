package repository;

import domain.Produs;
import org.junit.jupiter.api.Test;
import util.Settings;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryFactoryTest {

    @Test
    void createsTextRepositoriesWhenTypeText() throws Exception {
        Path file = Files.createTempFile("settings-text", ".properties");
        String content = """
                Repository = text
                Products = produse_test.txt
                Orders = comenzi_test.txt
                OrdersBinary = comenzi_bin_test.bin
                """;
        Files.writeString(file, content, StandardCharsets.UTF_8);

        Settings s = new Settings(file.toString());

        Repository<Produs> produsRepo = RepositoryFactory.createProdusRepository(s);
        assertTrue(produsRepo instanceof TextFileRepository);

        Repository<?> comandaRepo = RepositoryFactory.createComandaRepository(s, produsRepo);
        assertTrue(comandaRepo instanceof TextFileRepository);
    }

    @Test
    void createsBinaryRepositoriesWhenTypeBinary() throws Exception {
        Path file = Files.createTempFile("settings-bin", ".properties");
        String content = """
                Repository = binary
                Products = produse_bin_test.bin
                Orders = comenzi_test.txt
                OrdersBinary = comenzi_bin_test.bin
                """;
        Files.writeString(file, content, StandardCharsets.UTF_8);

        Settings s = new Settings(file.toString());

        Repository<Produs> produsRepo = RepositoryFactory.createProdusRepository(s);
        assertTrue(produsRepo instanceof ProdusBinaryFileRepository);

        Repository<?> comandaRepo = RepositoryFactory.createComandaRepository(s, produsRepo);
        assertTrue(comandaRepo instanceof ComandaBinaryFileRepository);
    }

    @Test
    void createsInMemoryRepositoriesWhenTypeMemory() throws Exception {
        Path file = Files.createTempFile("settings-mem", ".properties");
        String content = """
                Repository = memory
                Products = produse_test.txt
                Orders = comenzi_test.txt
                OrdersBinary = comenzi_bin_test.bin
                """;
        Files.writeString(file, content, StandardCharsets.UTF_8);

        Settings s = new Settings(file.toString());

        Repository<Produs> produsRepo = RepositoryFactory.createProdusRepository(s);
        assertTrue(produsRepo instanceof InMemoryRepository);

        Repository<?> comandaRepo = RepositoryFactory.createComandaRepository(s, produsRepo);
        assertTrue(comandaRepo instanceof InMemoryRepository);
    }
}