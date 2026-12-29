package demo;

import jakarta.persistence.*;

@Entity
public class Item {
    // IDENTITY: the INSERT runs at save(), not later at flush
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    protected Item() { }
    public Item(String name) { this.name = name; }
}
