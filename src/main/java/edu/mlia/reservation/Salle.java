package edu.mlia.reservation;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "salles")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@NamedEntityGraph(name = "Salle.reservations", attributeNodes = @NamedAttributeNode("reservations"))
public class Salle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true)
    String nom;

    @Column(nullable = false)
    int capacite;

    @ManyToMany
    @JoinTable(name = "salle_equipement",
            joinColumns = @JoinColumn(name = "salle_id"),
            inverseJoinColumns = @JoinColumn(name = "equipement_id"))
    Set<Equipement> equipements = new LinkedHashSet<>();

    @OneToMany(mappedBy = "salle", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Reservation> reservations = new ArrayList<>();

    protected Salle() {}

    public Salle(String nom, int capacite) {
        if (capacite < 1) throw new IllegalArgumentException("La capacité doit être positive.");
        this.nom = nom;
        this.capacite = capacite;
    }

    void addEquipment(Equipement equipement) {
        if (equipements.add(equipement)) equipement.salles.add(this);
    }

    Reservation book(Utilisateur user, Slot slot) {
        var reservation = new Reservation(this, user, slot);
        reservations.add(reservation);
        user.add(reservation);
        return reservation;
    }

    void remove(Reservation reservation) {
        reservations.remove(reservation);
        reservation.utilisateur.remove(reservation);
    }
}
