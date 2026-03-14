package repository;

import domain.Produs;
import exceptions.RepositoryException;

import java.sql.*;
import java.util.ArrayList;

public class ProdusDBRepository implements Repository<Produs> {

    private final String url;

    public ProdusDBRepository(String url) {
        this.url = url;
        createTableIfNeeded();

    }

    private void createTableIfNeeded() {
        String sql = "CREATE TABLE IF NOT EXISTS produse (" +
                "id INTEGER PRIMARY KEY, " +
                "categorie TEXT NOT NULL, " +
                "nume TEXT NOT NULL, " +
                "pret INTEGER NOT NULL" +
                ")";

        try (Connection conn = DriverManager.getConnection(url);
             Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la crearea tabelei produse", e);
        }
    }

    @Override
    public void addElement(Produs p) {
        String sql = "INSERT INTO produse(id, categorie, nume, pret) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getCategorie());
            ps.setString(3, p.getNume());
            ps.setInt(4, p.getPret());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la inserarea produsului", e);
        }
    }

    @Override
    public ArrayList<Produs> getAll() {
        ArrayList<Produs> result = new ArrayList<>();
        String sql = "SELECT * FROM produse";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produs p = new Produs(
                        rs.getInt("id"),
                        rs.getString("categorie"),
                        rs.getString("nume"),
                        rs.getInt("pret")
                );
                result.add(p);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la citirea produselor", e);
        }
        return result;
    }

    @Override
    public Produs getById(int id) {
        String sql = "SELECT * FROM produse WHERE id = ?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Produs(
                        rs.getInt("id"),
                        rs.getString("categorie"),
                        rs.getString("nume"),
                        rs.getInt("pret")
                );
            }
            return null;
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la căutarea produsului", e);
        }
    }

    @Override
    public void updateElement(Produs p) {
        String sql = "UPDATE produse SET categorie=?, nume=?, pret=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCategorie());
            ps.setString(2, p.getNume());
            ps.setInt(3, p.getPret());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la actualizarea produsului", e);
        }
    }

    @Override
    public void deleteElement(int id) {
        String sql = "DELETE FROM produse WHERE id=?";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la ștergerea produsului", e);
        }
    }

    @Override
    public boolean exists(int id) {
        return getById(id) != null;
    }

    @Override
    public int size() {
        String sql = "SELECT COUNT(*) FROM produse";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la calcularea dimensiunii", e);
        }
    }

    @Override
    public void clear() {
        String sql = "DELETE FROM produse";
        try (Connection conn = DriverManager.getConnection(url);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la golirea tabelei produse", e);
        }
    }

}



