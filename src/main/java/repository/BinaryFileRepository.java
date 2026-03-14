package repository;

import domain.Entity;
import exceptions.RepositoryException;

import java.io.*;
import java.util.ArrayList;

public abstract class BinaryFileRepository<T extends Entity> extends InMemoryRepository<T> {

    private final String filename;

    public BinaryFileRepository(String filename) {
        this.filename = filename;
        loadFromFile();
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        super.clear();

        File file = new File(filename);
        if (!file.exists() || file.length() == 0) {
            return; //daca nu exista fisierul, repo-ul ramane gol
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            ArrayList<T> list = (ArrayList<T>) ois.readObject();  //cu un ois citim ce e in fisier
            for (T e : list) {
                super.addElement(e);
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new RepositoryException("Eroarea la incarcarea fisierului binar" + filename, e);
        }
    }

    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(getAll()); //scriem in fisier cu un oos
        }catch (IOException ioe){
            throw new RepositoryException("Eroare la salvarea fisierului binar :" + filename, ioe);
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