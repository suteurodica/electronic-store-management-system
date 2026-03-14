package domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity //spune ca e entitate JPA
@Table(name="produse")//numele tabelului in SQL

  public class Produs extends domain.Entity {

    @Column(nullable = false)
    private String categorie;

    @Column(nullable = false)
    private String nume;

    @Column(nullable = false)
    private int pret;

    public Produs() {

    }

    public Produs(int id, String categorie, String nume, int pret) {
        super(id);
        this.categorie = categorie;
        this.nume = nume;
        this.pret = pret;
    }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public int getPret() { return pret; }
    public void setPret(int pret) { this.pret = pret; }

    @Override
    public String toString() {
        return "Produs{id=" + id + ", categorie='" + categorie + "', nume='" + nume + "', pret=" + pret + "}";
    }
}
