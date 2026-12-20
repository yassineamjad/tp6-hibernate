package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Employe {
    @Id @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false)
    private String nom;

    protected Employe() {}

    protected Employe(String nom) {
        this.nom = nom;
    }

    public Long id() {
        return id;
    }

    public String label() {
        return nom;
    }
}
