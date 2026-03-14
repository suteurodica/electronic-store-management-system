package repository;

import domain.Entity;
import exceptions.RepositoryException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public abstract class JsonFileRepository<T extends Entity> extends InMemoryRepository<T> {

    protected final String filename;

    public JsonFileRepository(String filename) {
        this.filename = filename;
        loadFromFile();
    }

    protected abstract T fromJson(String json);
    protected abstract String toJson(T entity);

    private void loadFromFile() {
        File file = new File(filename);

        if (!file.exists() || file.length() == 0) {
            return; // repo gol
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            List<T> list = new ArrayList<>();

            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isBlank()) {
                    list.add(fromJson(line.trim()));
                }
            }

            for (T e : list)
                super.addElement(e);

        } catch (Exception e) {
            throw new RepositoryException("Eroare la încărcarea JSON: " + filename, e);
        }
    }

    private void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (T e : getAll()) {
                pw.println(toJson(e));
            }
        } catch (IOException e) {
            throw new RepositoryException("Eroare la salvarea JSON: " + filename, e);
        }
    }

    @Override
    public void addElement(T e) {
        super.addElement(e);
        saveToFile();
    }

    @Override
    public void updateElement(T e) {
        super.updateElement(e);
        saveToFile();
    }

    @Override
    public void deleteElement(int id) {
        super.deleteElement(id);
        saveToFile();
    }

    @Override
    public void clear() {
        super.clear();
        saveToFile();
    }
}
