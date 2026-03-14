package ui;

import domain.Comanda;
import domain.Produs;
import service.ComandaService;
import service.ProdusService;
import util.IdGenerator;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ConsoleUI {
    private final ProdusService produsService;
    private final ComandaService comandaService;
    private final Scanner sc = new Scanner(System.in);
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public ConsoleUI(ProdusService produsService, ComandaService comandaService) {
        this.produsService = produsService;
        this.comandaService = comandaService;
    }

    public void run() {
        boolean go = true;
        while (go) {
            System.out.println("""
                === Magazin electronice ===
                1) Adaugă produs
                2) Listează produse
                3) Actualizează produs
                4) Șterge produs
                5) Creează comandă
                6) Listează comenzi
                7) Actualizează comandă
                8) Șterge comandă
                9) Rapoarte (Lab4)
                0) Ieșire
                Alege: """);

            String opt = sc.nextLine().trim();

            try {
                switch (opt) {
                    case "1" -> addProdus();
                    case "2" -> produsService.getAll().forEach(System.out::println);
                    case "3" -> updateProdus();
                    case "4" -> deleteProdus();
                    case "5" -> addComanda();
                    case "6" -> comandaService.getAll().forEach(System.out::println);
                    case "7" -> updateComanda();
                    case "8" -> deleteComanda();
                    case "9" -> showReportsMenu();      // <-- NOU
                    case "0" -> go = false;
                    default -> System.out.println("Opțiune invalidă.");
                }
            } catch (Exception e) {
                System.out.println("Eroare: " + e.getMessage());
            }
        }
    }

    // ================== Operatii produse ==================

    private void addProdus() {
        IdGenerator gen = new IdGenerator("id-seq.txt");
        int p1 = gen.next();
        System.out.print("Categorie: "); String cat = sc.nextLine();
        System.out.print("Nume: "); String nume = sc.nextLine();
        System.out.print("Preț: "); int pret = Integer.parseInt(sc.nextLine());
        produsService.create(new Produs(p1, cat, nume, pret));
        System.out.println("Produs adăugat!");
    }

    private void updateProdus() {
        System.out.print("ID de actualizat: "); int id = Integer.parseInt(sc.nextLine());
        Produs e = produsService.getById(id);
        if (e == null) {
            System.out.println("Nu există produs cu acest ID.");
            return;
        }
        System.out.print("Categorie (" + e.getCategorie() + "): ");
        String cat = sc.nextLine(); if (cat.isBlank()) cat = e.getCategorie();
        System.out.print("Nume (" + e.getNume() + "): ");
        String nume = sc.nextLine(); if (nume.isBlank()) nume = e.getNume();
        System.out.print("Preț (" + e.getPret() + "): ");
        String ps = sc.nextLine(); int pret = ps.isBlank()? e.getPret() : Integer.parseInt(ps);
        produsService.update(new Produs(id, cat, nume, pret));
        System.out.println("Actualizat!");
    }

    private void deleteProdus() {
        System.out.print("ID de șters: "); int id = Integer.parseInt(sc.nextLine());
        produsService.delete(id);
        System.out.println("Șters!");
    }

    // ================== Operatii comenzi ==================

    private void addComanda() throws Exception {
        System.out.print("ID comandă: "); int id = Integer.parseInt(sc.nextLine());
        System.out.print("ID-urile produselor (virgulă, pot fi duplicate): ");
        List<Integer> ids = Arrays.stream(sc.nextLine().split(","))
                .map(String::trim).filter(s -> !s.isBlank()).map(Integer::parseInt)
                .collect(Collectors.toList());
        System.out.print("Data livrare (yyyy-MM-dd): ");
        Date data = sdf.parse(sc.nextLine());
        comandaService.create(id, ids, data);
        System.out.println("Comandă creată!");
    }

    private void deleteComanda() {
        System.out.print("ID comandă de șters: ");
        int id = Integer.parseInt(sc.nextLine());
        comandaService.delete(id);
        System.out.println("Comandă ștearsă!");
    }

    private void updateComanda() throws Exception {
        System.out.print("ID comandă de actualizat: ");
        int id = Integer.parseInt(sc.nextLine());

        Comanda c = comandaService.getById(id);
        if (c == null) {
            System.out.println("Nu există comandă cu ID-ul dat.");
            return;
        }

        System.out.print("ID-urile produselor noi (virgulă, enter pt. a păstra lista): ");
        String line = sc.nextLine();
        List<Integer> ids;
        if (line.isBlank()) {
            ids = c.getProduse().stream().map(Produs::getId).collect(Collectors.toList());
        } else {
            ids = Arrays.stream(line.split(","))
                    .map(String::trim).filter(s -> !s.isBlank()).map(Integer::parseInt)
                    .collect(Collectors.toList());
        }

        System.out.print("Data livrare nouă (yyyy-MM-dd, enter pt. a păstra " +
                sdf.format(c.getDataLivrare()) + "): ");
        String ds = sc.nextLine();
        Date data = ds.isBlank() ? c.getDataLivrare() : sdf.parse(ds);

        comandaService.update(id, ids, data);
        System.out.println("Comandă actualizată!");
    }

    // ================== Sub-meniu Rapoarte (Lab4) ==================

    private void showReportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("""
                    
                    === Rapoarte (Lab4) ===
                    1) Număr produse comandate pe categorie
                    2) Încăsări pe lună
                    3) Produse sortate descrescător după încăsări
                    0) Înapoi
                    Alege: """);

            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1" -> raportNumarProdusePeCategorie();
                case "2" -> raportIncasariPeLuna();
                case "3" -> raportProduseDupaIncasari();
                case "0" -> back = true;
                default -> System.out.println("Opțiune invalidă.");
            }
        }
    }

    private void raportNumarProdusePeCategorie() {
        System.out.println("\n--- Număr produse comandate pe categorie ---");
        var rezultat = comandaService.numarProdusePeCategorie();

        if (rezultat.isEmpty()) {
            System.out.println("Nu există comenzi înregistrate.");
            return;
        }

        rezultat.forEach((categorie, numar) ->
                System.out.println(categorie + " -> " + numar + " produse comandate")
        );
    }

    private void raportIncasariPeLuna() {
        System.out.println("\n--- Încăsări pe lună ---");
        var rezultat = comandaService.incasariPeLuna();

        if (rezultat.isEmpty()) {
            System.out.println("Nu există comenzi înregistrate.");
            return;
        }

        rezultat.forEach((luna, suma) ->
                System.out.println(luna + " -> " + suma + " lei")
        );
    }

    private void raportProduseDupaIncasari() {
        System.out.println("\n--- Produse sortate descrescător după încăsări ---");
        var lista = comandaService.produseDupaIncasari();

        if (lista.isEmpty()) {
            System.out.println("Nu există comenzi înregistrate.");
            return;
        }

        for (ComandaService.ProdusIncasari pi : lista) {
            System.out.println(pi);
        }
    }
}
