package repository;

import domain.Entity;

import java.util.ArrayList;

public interface Repository<T extends Entity> {
    void addElement(T e);
    ArrayList<T> getAll();
    T getById(int id);
    void updateElement(T e);
    void deleteElement(int id);
    boolean exists(int id);
    int size();
    void clear();
}