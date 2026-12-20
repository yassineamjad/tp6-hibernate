package edu.mlia.reservation;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "equipements")
public class Equipement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true)
    String nom;

    @ManyToMany(mappedBy = "equipements")
    Set<Salle> salles = new LinkedHashSet<>();

    protected Equipement() {}

    public Equipement(String nom) {
        this.nom = nom;
    }
}
