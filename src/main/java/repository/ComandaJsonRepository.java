package repository;

import domain.Comanda;
import domain.Produs;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ComandaJsonRepository extends JsonFileRepository<Comanda> {

    private final Repository<Produs> produseRepo;
    private final SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy");

    public ComandaJsonRepository(String filename, Repository<Produs> produseRepo) {
        super(filename);
        this.produseRepo = produseRepo;
    }

    @Override
    protected Comanda fromJson(String json) {
        // {"id":10,"data":"20.11.2025","produse":[1,2,3]}

        json = json.replace("{", "").replace("}", "");
        String[] parts = json.split(",");

        int id = Integer.parseInt(parts[0].split(":")[1]);

        String dateStr = parts[1].split(":")[1].replace("\"", "");
        Date data;
        try {
            data = formatter.parse(dateStr);
        } catch (Exception e) {
            throw new RuntimeException("Data invalidă JSON: " + dateStr);
        }

        String prodList = json.substring(json.indexOf("[") + 1, json.indexOf("]"));
        String[] ids = prodList.split(",");

        ArrayList<Produs> produse = new ArrayList<>();
        for (String s : ids) {
            if (!s.isBlank()) {
                int prodId = Integer.parseInt(s.trim());
                produse.add(produseRepo.getById(prodId));
            }
        }

        return new Comanda(id, produse, data);
    }

    @Override
    protected String toJson(Comanda c) {
        StringBuilder ids = new StringBuilder();
        for (Produs p : c.getProduse()) {
            if (ids.length() > 0) ids.append(",");
            ids.append(p.getId());
        }

        return String.format(
                "{\"id\":%d,\"data\":\"%s\",\"produse\":[%s]}",
                c.getId(),
                formatter.format(c.getDataLivrare()),
                ids
        );
    }
}
