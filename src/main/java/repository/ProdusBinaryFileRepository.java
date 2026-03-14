package repository;

import domain.Produs;

public class ProdusBinaryFileRepository extends BinaryFileRepository<Produs> {

    public ProdusBinaryFileRepository(String fileName) {
        super(fileName); //constructorul de la BinaryFileRepository cred
    }
}

//pentru binar nu trebuie să implementăm readEntity/writeEntity, deoarece se serializează automat.
