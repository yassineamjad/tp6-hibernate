package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "categorie")
public abstract class Vehicule {
    @Id @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String marque;

    protected Vehicule() {}

    protected Vehicule(String marque) {
        this.marque = marque;
    }

    public Long id() {
        return id;
    }

    public String label() {
        return marque;
    }
}
