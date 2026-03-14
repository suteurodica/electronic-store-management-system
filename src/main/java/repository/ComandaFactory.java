package repository;

import domain.Comanda;
import domain.Produs;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ComandaFactory implements Factory<Comanda>{

    private final Repository<Produs> produseRepo;
    private final SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

    public ComandaFactory(Repository<Produs> produseRepo){
        this.produseRepo = produseRepo;
    }

    @Override
    public Comanda fromLine(String line){
        // linia are forma: id;dd.MM.yyyy;id1,id2,id3
        String[] parts = line.split(";");
        if (parts.length != 3) {
            return null;
        }

        int id = Integer.parseInt(parts[0].trim());

        Date dataLivrare;
        try {
            dataLivrare = formatter.parse(parts[1].trim());
        } catch (ParseException e) {
            throw new RuntimeException("Data invalida: " + parts[1]);
        }

        ArrayList<Produs> produses = new ArrayList<>();
        String produsePart = parts[2].trim();
        if(!produsePart.isEmpty()){
            String[] idStrings = produsePart.split(",");
            for(String idStr : idStrings){
                int prodId = Integer.parseInt(idStr.trim());
                Produs produs = produseRepo.getById(prodId);
                if (produs != null) {
                    produses.add(produs);
                }

            }
        }
        return new Comanda(id, produses, dataLivrare);
    }

    @Override
    public String toLine(Comanda c) {
        int id = c.getId();
        String dateString = formatter.format(c.getDataLivrare());

        StringBuilder produsIds = new StringBuilder();
        for (Produs p : c.getProduse()) {
            if (produsIds.length() > 0) {
                produsIds.append(',');
            }
            produsIds.append(p.getId());
        }

        return id + ";" + dateString + ";" + produsIds;
    }
}
