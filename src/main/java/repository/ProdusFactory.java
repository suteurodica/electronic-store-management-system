package repository;

import domain.Produs;

public class ProdusFactory implements Factory<Produs>{

    @Override
    public Produs fromLine(String line)
    {
        //linia are forma: id;categorie;nume;pret
        String[] parts = line.split(";");
        if(parts.length !=4){
            return null;
        }

        int id = Integer.parseInt(parts[0].trim());
        String categorie = parts[1].trim();
        String nume = parts[2].trim();
        int pret = Integer.parseInt(parts[3].trim());

        return new Produs(id,categorie,nume,pret);
    }

    @Override
    public String toLine(Produs p)
    {
        return p.getId() + ";" +
                p.getCategorie() + ";" +
                p.getNume() + ";" +
                p.getPret();
    }
}
