package service;

import domain.Comanda;
import domain.Produs;
import repository.Repository;

import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;



public class ComandaService {
    private final Repository<Comanda> comenziRepo;
    private final Repository<Produs> produseRepo;

    public ComandaService(Repository<Comanda> comenziRepo, Repository<Produs> produseRepo) {
        this.comenziRepo = comenziRepo;
        this.produseRepo = produseRepo;
    }

    public Comanda create(int id, List<Integer> idProduse, Date dataLivrare) {
        if (idProduse == null || idProduse.isEmpty())
            throw new IllegalArgumentException("Comanda trebuie să aibă cel puțin un produs.");
        if (dataLivrare == null)
            throw new IllegalArgumentException("Data de livrare este obligatorie.");

        ArrayList<Produs> produse = new ArrayList<>();
        for (int pid : idProduse) {
            Produs p = produseRepo.getById(pid);
            if (p == null)
                throw new RuntimeException("Produs inexistent: " + pid);
            produse.add(p); // pot exista duplicate
        }

        Comanda c = new Comanda(id, produse, dataLivrare);
        comenziRepo.addElement(c);
        return c;
    }

    public ArrayList<Comanda> getAll() { return comenziRepo.getAll(); }

    public Comanda getById(int id) {
        return comenziRepo.getById(id);
    }

    public void delete(int id) {
        comenziRepo.deleteElement(id);
    }

    public Comanda update(int id, List<Integer> idProduse, Date dataLivrare) {
        ArrayList<Produs> produse = new ArrayList<>();
        for (int pid : idProduse) {
            Produs p = produseRepo.getById(pid);
            if (p == null)
                throw new RuntimeException("Produs inexistent: " + pid);
            produse.add(p);
        }
        Comanda c = new Comanda(id, produse, dataLivrare);
        comenziRepo.updateElement(c);
        return c;
    }

    private int total(Comanda c) {
        return c.getProduse()
                .stream()
                .mapToInt(Produs::getPret)
                .sum();
    }

//===Rapoarte===

    /**
     * 1) Numarul de produse comandate din fiecare categorie,
     *    sortat descrescator dupa numar.
     *
     *  Returneaza: Map<categorie, numarProduse>
     */

    public Map<String, Long> numarProdusePeCategorie() {
        return comenziRepo.getAll().stream()
                // luăm toate produsele din toate comenzile
                .flatMap(c -> c.getProduse().stream())// transformam stream ul de liste de Produ intr un stream de Produs
                // grupăm după categorie și numărăm câte produse au fost comandate
                .collect(Collectors.groupingBy(
                        Produs::getCategorie,
                        Collectors.counting()
                ))
                // sortăm descrescător după număr
                .entrySet()//Set<Map.Entry<String, Long>>
                .stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                // punem într-un LinkedHashMap ca să păstrăm ordinea
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    /**
     * 2) Cele mai profitabile luni ale anului (în funcție de
     *    încasările totale ale magazinului din comenzile înregistrate în acea perioadă).
     *
     *  Returneaza: Map<Month, incasariTotale>, sortat descrescator dupa incasari.
     */


    public Map<Month, Integer> incasariPeLuna() {
        return comenziRepo.getAll().stream()
                .collect(Collectors.groupingBy(  //grouping by ii trimite comenzile doar dintr o anumita luna
                        c -> {
                            LocalDate d = c.getDataLivrare().toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate();
                            return d.getMonth();
                        },
                        Collectors.summingInt(this::total)   // folosim helper-ul total(c)
                ))
                .entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    /**
     * 3) Lista produselor sortată descrescător după încasări.
     *
     *    Încăsare produs = preț * numărul total de apariții în toate comenzile.
     *
     *  Returnează o listă de obiecte ProdusIncasari (produs + cantitate + încăsări).
     */

    public List<ProdusIncasari> produseDupaIncasari() {
        // Map<idProdus, numarAparitiiInToateComenzile>
        Map<Integer, Long> counts = comenziRepo.getAll().stream()
                .flatMap(c -> c.getProduse().stream())
                .collect(Collectors.groupingBy(
                        Produs::getId,
                        Collectors.counting()
                ));  //1,10;2,50;

        return counts.entrySet().stream()
                .map(e -> {
                    Produs p = produseRepo.getById(e.getKey());
                    long cant = e.getValue();
                    return new ProdusIncasari(p, cant);
                })
                .sorted((a, b) -> Long.compare(b.getIncasari(), a.getIncasari()))
                .collect(Collectors.toList());
    }

    // ================== DTO pentru raportul 3 ==================

    public static class ProdusIncasari {
        private final Produs produs;
        private final long cantitate;
        private final long incasari;

        public ProdusIncasari(Produs produs, long cantitate) {
            this.produs = produs;
            this.cantitate = cantitate;
            this.incasari = produs == null ? 0 : (long) produs.getPret() * cantitate;
        }

        public Produs getProdus() {
            return produs;
        }

        public long getCantitate() {
            return cantitate;
        }

        public long getIncasari() {
            return incasari;
        }

        @Override
        public String toString() {
            if (produs == null) {
                return "Produs necunoscut - " + cantitate + " buc, " + incasari + " lei";
            }
            return produs.getNume() + " (" + produs.getCategorie() + ") - " +
                    cantitate + " buc, " + incasari + " lei";
        }
    }




}
