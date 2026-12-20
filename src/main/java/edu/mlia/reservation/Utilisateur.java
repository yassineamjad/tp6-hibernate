package edu.mlia.reservation;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "utilisateurs")
public class Utilisateur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String nom;

    @Column(nullable = false, unique = true)
    String email;

    @OneToMany(mappedBy = "utilisateur")
    List<Reservation> reservations = new ArrayList<>();

    protected Utilisateur() {}

    String name() {
        return nom;
    }

    void add(Reservation reservation) {
        reservations.add(reservation);
    }

    void remove(Reservation reservation) {
        reservations.remove(reservation);
    }

    public Utilisateur(String nom, String email) {
        this.nom = nom;
        this.email = email;
    }
}
