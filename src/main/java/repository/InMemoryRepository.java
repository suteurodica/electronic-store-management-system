package repository;

import domain.Entity;
import exceptions.DuplicateIdException;
import exceptions.ObjectNotFoundException;

import java.util.ArrayList;
import java.util.Optional;

public class InMemoryRepository<T extends Entity> implements Repository<T> {
    private final ArrayList<T> data = new ArrayList<>();

    @Override
    public void addElement(T e) {
        if (exists(e.getId()))
            throw new DuplicateIdException("ID deja existent: " + e.getId());
        data.add(e);
    }

    @Override
    public ArrayList<T> getAll() { return new ArrayList<>(data); }

    @Override
    public T getById(int id) {
        Optional<T> found = data.stream().filter(x -> x.getId() == id).findFirst();
        return found.orElse(null);
    }

    //Optional<T> este o „cutie” care spune dacă obiectul există sau nu.

    @Override
    public void updateElement(T e) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == e.getId()) {
                data.set(i, e);
                return;
            }
        }

    }

    @Override
    public void deleteElement(int id) {
        T e = getById(id);
        if (e == null)
            throw new ObjectNotFoundException("Nu există entitate cu ID " + id);
        data.remove(e);
    }

    @Override
    public boolean exists(int id) {
        return getById(id) != null; }

    @Override
    public int size() { return data.size(); }

    @Override
    public void clear() { data.clear(); }
}
