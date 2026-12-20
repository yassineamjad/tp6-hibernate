package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class Produit {
    @Id @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String nom;

    protected Produit() {}

    protected Produit(String nom) {
        this.nom = nom;
    }

    public Long id() {
        return id;
    }

    public String label() {
        return nom;
    }
}
