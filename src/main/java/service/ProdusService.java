package service;

import domain.Produs;
import repository.Repository;

import java.util.ArrayList;

public class ProdusService {
    private final Repository<Produs> repo;

    public ProdusService(Repository<Produs> repo) {
        this.repo = repo;
    }

    public void create(Produs p) {
        validate(p);
        repo.addElement(p);
    }

    public ArrayList<Produs> getAll() { return repo.getAll(); }

    public Produs getById(int id) {
        Produs p = repo.getById(id);
        if (p == null) throw new RuntimeException("Produs inexistent: " + id);
        return p;
    }

    public void update(Produs p) {
        validate(p);
        repo.updateElement(p);
    }

    public void delete(int id) {
        repo.deleteElement(id);
    }

    private void validate(Produs p) {
        StringBuilder sb = new StringBuilder(); //pregatim un ,,colector " pt mesajele de eroare, putem avea una sau mai multe greseli le punem pe toate in acelasi mesaj
        if (p.getNume() == null || p.getNume().isBlank()) sb.append("Nume invalid. ");
        if (p.getCategorie() == null || p.getCategorie().isBlank()) sb.append("Categorie invalidă. ");
        if (p.getPret() <= 0) sb.append("Prețul trebuie să fie > 0. ");
        if (sb.length() > 0) throw new IllegalArgumentException(sb.toString());
        //Dacă s-au strâns mesaje în sb, înseamnă că produsul este invalid.
    }
}
