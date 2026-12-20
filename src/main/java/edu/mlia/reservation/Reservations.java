package edu.mlia.reservation;

import jakarta.persistence.*;
import java.util.List;
import java.util.NoSuchElementException;

final class Reservations {
    private final EntityManagerFactory factory;
    private final RoomRepository rooms = new RoomRepository();

    Reservations(EntityManagerFactory factory) {
        this.factory = factory;
    }

    long book(long roomId, long userId, Slot slot) {
        return Database.transaction(factory, em -> {
            Salle room = require(em.find(Salle.class, roomId, LockModeType.PESSIMISTIC_WRITE), roomId);
            Utilisateur user = require(em.find(Utilisateur.class, userId), userId);
            ensureFree(em, roomId, null, slot);
            Reservation reservation = room.book(user, slot);
            em.persist(reservation);
            return reservation.id;
        });
    }

    void move(long reservationId, Slot slot) {
        retry(() -> Database.transaction(factory, em -> {
            Reservation reservation = require(em.find(Reservation.class, reservationId), reservationId);
            long roomId = (Long) factory.getPersistenceUnitUtil().getIdentifier(reservation.salle);
            em.find(Salle.class, roomId, LockModeType.PESSIMISTIC_WRITE);
            ensureFree(em, roomId, reservationId, slot);
            reservation.move(slot);
            return null;
        }));
    }

    static void retry(Runnable operation) {
        for (int attempt = 1; ; attempt++) {
            try {
                operation.run();
                return;
            } catch (OptimisticLockException | RollbackException failure) {
                boolean concurrent = failure instanceof OptimisticLockException
                        || failure.getCause() instanceof OptimisticLockException;
                if (!concurrent || attempt == 3) throw failure;
            }
        }
    }

    void cancel(long id) {
        Database.transaction(factory, em -> {
            Reservation reservation = require(em.find(Reservation.class, id), id);
            Salle salle = reservation.salle;
            salle.remove(reservation);
            return null;
        });
    }

    List<RoomRepository.Room> available(Slot slot) {
        return Database.transaction(factory, em -> rooms.available(em, slot));
    }

    RoomRepository.Page search(RoomRepository.Filter filter, int page, int size) {
        return Database.transaction(factory, em -> rooms.find(em, filter, page, size));
    }

    private static void ensureFree(EntityManager em, long roomId, Long exceptId, Slot slot) {
        String ignore = exceptId == null ? "" : " and r.id <> :except";
        var query = em.createQuery("""
                select count(r) from Reservation r where r.salle.id = :room
                    and r.debut < :fin and r.fin > :debut
                """ + ignore, Long.class).setParameter("room", roomId)
                .setParameter("debut", slot.start()).setParameter("fin", slot.end());
        if (exceptId != null) query.setParameter("except", exceptId);
        if (query.getSingleResult() > 0) throw new IllegalStateException("Le créneau est déjà occupé.");
    }

    private static <T> T require(T row, long id) {
        if (row == null) throw new NoSuchElementException("Identifiant introuvable : " + id);
        return row;
    }
}
