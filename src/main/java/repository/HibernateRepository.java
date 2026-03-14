package repository;

import domain.Entity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class HibernateRepository<T extends Entity> implements Repository<T> {

    private final Class<T> clazz;
    private final SessionFactory sessionFactory;

    public HibernateRepository(SessionFactory sessionFactory, Class<T> clazz) {
        this.sessionFactory = sessionFactory;
        this.clazz = clazz;
    }

    @Override
    public void addElement(T e) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.merge(e);   // merge ca să accepte și entități cu relații (Comanda cu produse)             (id exista update, nu exista insert)
            tx.commit();
        }
    }

    @Override
    public ArrayList<T> getAll() {
        try (Session session = sessionFactory.openSession()) {
            List<T> list = session
                    .createQuery("from " + clazz.getSimpleName(), clazz)     //SELECT * FROM produse
                    .getResultList();
            return new ArrayList<>(list);
        }
    }

    @Override
    public T getById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(clazz, id);
        }
    }

    @Override
    public void updateElement(T e) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.merge(e);
            tx.commit();
        }
    }

    @Override
    public void deleteElement(int id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            T entity = session.get(clazz, id);
            if (entity != null) {
                session.remove(entity);
            }
            tx.commit();
        }
    }

    @Override
    public boolean exists(int id) {
        return getById(id) != null;
    }

    @Override
    public int size() {
        try (Session session = sessionFactory.openSession()) {
            Long count = session
                    .createQuery("select count(e) from " + clazz.getSimpleName() + " e", Long.class)
                    .getSingleResult();
            return count.intValue();
        }
    }

    @Override
    public void clear() {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.createQuery("delete from " + clazz.getSimpleName()).executeUpdate();
            tx.commit();
        }
    }
}