package repository;

import domain.Produs;

public class ProdusJsonRepository extends JsonFileRepository<Produs> {

    public ProdusJsonRepository(String filename) {
        super(filename);
    }

    @Override
    protected Produs fromJson(String json) {
        // format: {"id":1,"categorie":"Laptop","nume":"Lenovo","pret":2500}
        json = json.replace("{", "").replace("}", "");
        String[] parts = json.split(",");

        int id = Integer.parseInt(parts[0].split(":")[1]);
        String categorie = parts[1].split(":")[1].replace("\"", "");
        String nume = parts[2].split(":")[1].replace("\"", "");
        int pret = Integer.parseInt(parts[3].split(":")[1]);

        return new Produs(id, categorie, nume, pret);
    }

    @Override
    protected String toJson(Produs p) {
        return String.format(
                "{\"id\":%d,\"categorie\":\"%s\",\"nume\":\"%s\",\"pret\":%d}",
                p.getId(), p.getCategorie(), p.getNume(), p.getPret()
        );
    }
}
