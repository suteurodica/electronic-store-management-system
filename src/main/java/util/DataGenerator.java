package util;

import domain.Produs;
import service.ComandaService;
import service.ProdusService;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

public class DataGenerator {

    public static void populate(ProdusService produsService,
                                ComandaService comandaService) throws Exception {
        Random rnd = new Random();
//        String[] categorii = {"Electrocasnice", "Gadget", "Jucarii", "Sport", "Carti"};
//        String[] numeProduse = {"Mixer", "Telefon", "Laptop", "Minge", "Puzzle", "Carte", "Mouse", "Monitor"};


        String[] categorii = {"Telefon", "Laptop", "Ceas", "Tableta", "Casti"};
        String[] numeProduse = {"Apple", "Samsung", "Lenovo", "Oppo", "Huawei", "Xiaomi", "OnePlus"};

        // 30-40 produse
        for (int i = 1; i <= 40; i++) {
            String cat = categorii[rnd.nextInt(categorii.length)];
            String nume = numeProduse[rnd.nextInt(numeProduse.length)] + " " + i;
            int pret = 10 + rnd.nextInt(7000);
            produsService.create(new Produs(i, cat, nume, pret));
        }

        // ~100 comenzi
        List<Produs> toate = produsService.getAll();
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, 2024);

        int idComanda = 1;
        for (int i = 0; i < 100; i++) {
            cal.set(Calendar.DAY_OF_YEAR, 1 + rnd.nextInt(365));

            int nrProduse = 1 + rnd.nextInt(5);
            List<Integer> ids = new ArrayList<>();
            for (int j = 0; j < nrProduse; j++) {
                Produs p = toate.get(rnd.nextInt(toate.size()));
                ids.add(p.getId());
            }

            comandaService.create(idComanda++, ids, cal.getTime());
        }
    }
}
