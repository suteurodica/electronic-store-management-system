package domain;

import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

import java.io.Serializable;

@MappedSuperclass
public abstract class Entity implements Serializable {

    @Id
    protected int id;      // cheia primară în tabelele copil

    public Entity() {}

    public Entity(int id) { this.id = id; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
}