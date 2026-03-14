package repository;

public interface Factory<T> {

    T fromLine(String line);

    String toLine(T entity);
}
