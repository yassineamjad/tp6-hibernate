package edu.mlia.reservation;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations", indexes = @Index(name = "idx_reservation_room_dates", columnList = "salle_id,debut,fin"))
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Version
    long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "salle_id", nullable = false)
    Salle salle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    Utilisateur utilisateur;

    @Column(nullable = false)
    LocalDateTime debut;

    @Column(nullable = false)
    LocalDateTime fin;

    protected Reservation() {}

    Reservation(Salle salle, Utilisateur utilisateur, Slot slot) {
        this.salle = salle;
        this.utilisateur = utilisateur;
        move(slot);
    }

    void move(Slot slot) {
        debut = slot.start();
        fin = slot.end();
    }
}
