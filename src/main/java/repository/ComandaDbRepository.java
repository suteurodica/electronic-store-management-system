package repository;

import domain.Comanda;
import domain.Produs;
import exceptions.RepositoryException;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/*CREATE TABLE IF NOT EXISTS comenzi (
    id INTEGER PRIMARY KEY,
    data_livrare TEXT NOT NULL  -- o stocăm ca yyyy-MM-dd
);

CREATE TABLE IF NOT EXISTS comanda_produse (
    comanda_id INTEGER NOT NULL,
    produs_id  INTEGER NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES comenzi(id),
    FOREIGN KEY (produs_id)  REFERENCES produse(id)
);*/

public class ComandaDbRepository implements Repository<Comanda> {

    private final String url;
    private final Repository<Produs> produseRepo;
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");


    public ComandaDbRepository(String url, Repository<Produs> produseRepo) {
        this.url = url;
        this.produseRepo = produseRepo;
        createTablesIfNeeded();
    }

    private void createTablesIfNeeded() {
        String sqlComenzi = "CREATE TABLE IF NOT EXISTS comenzi (" +
                "id INTEGER PRIMARY KEY, " +
                "data_livrare TEXT NOT NULL)";
        String sqlLeg = "CREATE TABLE IF NOT EXISTS comanda_produse (" +
                "comanda_id INTEGER NOT NULL, " +
                "produs_id INTEGER NOT NULL)";
        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement()) {
            st.execute(sqlComenzi);
            st.execute(sqlLeg);
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la crearea tabelelor comenzi", e);
        }
    }

    @Override
    public void addElement(Comanda c) {
        String sqlComanda = "INSERT INTO comenzi(id, data_livrare) VALUES (?, ?)";
        String sqlLeg = "INSERT INTO comanda_produse(comanda_id, produs_id) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(url)) {
            conn.setAutoCommit(false);

            try (PreparedStatement psC = conn.prepareStatement(sqlComanda)) {
                psC.setInt(1, c.getId());
                psC.setString(2, sdf.format(c.getDataLivrare()));
                psC.executeUpdate();
            }

            try (PreparedStatement psL = conn.prepareStatement(sqlLeg)) {
                for (Produs p : c.getProduse()) {
                    psL.setInt(1, c.getId());
                    psL.setInt(2, p.getId());
                    psL.addBatch();
                }
                psL.executeBatch();
            }

            conn.commit();
        } catch (Exception e) {
            throw new RepositoryException("Eroare la inserarea comenzii", e);
        }
    }

    @Override
    public ArrayList<Comanda> getAll() {
        ArrayList<Comanda> result = new ArrayList<>();
        String sqlComenzi = "SELECT * FROM comenzi";
        String sqlLeg = "SELECT produs_id FROM comanda_produse WHERE comanda_id = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement psC = conn.prepareStatement(sqlComenzi);
             ResultSet rsC = psC.executeQuery()) {

            while (rsC.next()) {
                int id = rsC.getInt("id");
                Date data = sdf.parse(rsC.getString("data_livrare"));

                List<Produs> produse = new ArrayList<>();
                try (PreparedStatement psL = conn.prepareStatement(sqlLeg)) {
                    psL.setInt(1, id);
                    try (ResultSet rsL = psL.executeQuery()) {
                        while (rsL.next()) {
                            int pid = rsL.getInt("produs_id");
                            Produs p = produseRepo.getById(pid);
                            if (p != null) produse.add(p);
                        }
                    }
                }

                Comanda c = new Comanda(id, produse, data);
                result.add(c);
            }

        } catch (Exception e) {
            throw new RepositoryException("Eroare la citirea comenzilor", e);
        }
        return result;
    }

    @Override
    public boolean exists(int id) {
        return getById(id) != null;
    }


    @Override
    public int size() {
        String sql = "SELECT COUNT(*) FROM comenzi";
        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next())
                return rs.getInt(1);
            return 0;

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la size() în ComandaDbRepository", e);
        }
    }

    @Override
    public Comanda getById(int id) {
        String sqlC = "SELECT * FROM comenzi WHERE id = ?";
        String sqlLeg = "SELECT produs_id FROM comanda_produse WHERE comanda_id = ?";

        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement psC = conn.prepareStatement(sqlC)) {

            psC.setInt(1, id);
            ResultSet rs = psC.executeQuery();

            if (!rs.next())
                return null; // nu există comanda

            Date dataLivrare = sdf.parse(rs.getString("data_livrare"));

            List<Produs> produse = new ArrayList<>();

            try (PreparedStatement psL = conn.prepareStatement(sqlLeg)) {
                psL.setInt(1, id);
                ResultSet rsL = psL.executeQuery();
                while (rsL.next()) {
                    int pid = rsL.getInt("produs_id");
                    Produs p = produseRepo.getById(pid);
                    if (p != null) produse.add(p);
                }
            }

            return new Comanda(id, produse, dataLivrare);

        } catch (Exception e) {
            throw new RepositoryException("Eroare la getById în ComandaDbRepository", e);
        }
    }

    @Override
    public void updateElement(Comanda c) {
        String sqlUpdate = "UPDATE comenzi SET data_livrare = ? WHERE id = ?";
        String sqlDeleteOld = "DELETE FROM comanda_produse WHERE comanda_id = ?";
        String sqlInsertNew = "INSERT INTO comanda_produse(comanda_id, produs_id) VALUES (?, ?)";

        try (Connection conn = DriverManager.getConnection(url)) {
            conn.setAutoCommit(false);

            // actualizează data
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setString(1, sdf.format(c.getDataLivrare()));
                ps.setInt(2, c.getId());
                ps.executeUpdate();
            }

            // șterge vechile legături
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteOld)) {
                ps.setInt(1, c.getId());
                ps.executeUpdate();
            }

            // inserează noile legături
            try (PreparedStatement ps = conn.prepareStatement(sqlInsertNew)) {
                for (Produs p : c.getProduse()) {
                    ps.setInt(1, c.getId());
                    ps.setInt(2, p.getId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            conn.commit();

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la updateElement în ComandaDbRepository", e);
        }
    }

    @Override
    public void deleteElement(int id) {
        String sqlLeg = "DELETE FROM comanda_produse WHERE comanda_id = ?";
        String sqlC = "DELETE FROM comenzi WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(url)) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlLeg)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlC)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la ștergerea comenzii", e);
        }
    }


    @Override
    public void clear() {
        String sqlLeg = "DELETE FROM comanda_produse";
        String sqlC = "DELETE FROM comenzi";

        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement()) {

            st.executeUpdate(sqlLeg);
            st.executeUpdate(sqlC);

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la clear() în ComandaDbRepository", e);
        }
    }

}






