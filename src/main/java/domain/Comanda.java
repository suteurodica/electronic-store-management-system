package domain;

import jakarta.persistence.*;
import jakarta.persistence.Entity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "comenzi")
public class Comanda extends domain.Entity {

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "comanda_produse",
            joinColumns = @JoinColumn(name = "comanda_id"),
            inverseJoinColumns = @JoinColumn(name = "produs_id")
    )
    private List<Produs> produse = new ArrayList<>();
    //cand incarca entitatea Hibernate foloseste propriile tipuri de colectii(PersistentBag) care impl List, nu ArrayList

    @Temporal(TemporalType.DATE)
    @Column(name = "data_livrare", nullable = false)
    private Date dataLivrare;

    public Comanda() {}

    public Comanda(int id, List<Produs> produse, Date dataLivrare) {
        super(id);
        if (produse != null) this.produse.addAll(produse);
        this.dataLivrare = dataLivrare;
    }

    public List<Produs> getProduse() { return produse; }
    public void setProduse(List<Produs> produse) {
        this.produse = produse;   // Hibernate are nevoie să seteze direct PersistentBag
    }


    public Date getDataLivrare() { return dataLivrare; }
    public void setDataLivrare(Date dataLivrare) { this.dataLivrare = dataLivrare; }

    public int total() {
        int suma = 0;
        for (Produs p : produse) suma += p.getPret();
        return suma;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Comanda{id=").append(id)
                .append(", dataLivrare=").append(dataLivrare)
                .append(", total=").append(total())
                .append("}\n   Produse:\n");

        for (Produs p : produse) {
            sb.append("      - ").append(p.getNume())
                    .append(" (").append(p.getCategorie())
                    .append(", ").append(p.getPret()).append(" lei)\n");
        }

        return sb.toString();
    }

}
