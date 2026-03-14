package repository;

import domain.Comanda;

public class ComandaBinaryFileRepository extends BinaryFileRepository<Comanda> {

    public ComandaBinaryFileRepository(String filename) {
        super(filename);
    }
}