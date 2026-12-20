package edu.mlia.reservation;

import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.RollbackException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 9, 12, 9, 0);
    private static final Slot SLOT = new Slot(START, START.plusHours(1));

    @Test
    void modelsRelationsAndDeletesOrphan() throws Exception {
        try (var factory = Database.open("jdbc:h2:mem:relations", false, false)) {
            long[] ids = seed(factory);
            var service = new Reservations(factory);
            long booking = service.book(ids[0], ids[2], SLOT);
            Database.transaction(factory, em -> {
                var salle = em.find(Salle.class, ids[0]);
                assertEquals("Projecteur", salle.equipements.iterator().next().nom);
                assertEquals("Salma", salle.reservations.getFirst().utilisateur.name());
                return null;
            });
            service.cancel(booking);
            Database.transaction(factory, em -> {
                assertNull(em.find(Reservation.class, booking));
                assertNotNull(em.find(Utilisateur.class, ids[2]));
                assertEquals(1, em.find(Salle.class, ids[0]).equipements.size());
                return null;
            });
        }
    }

    @Test
    void checksAvailabilityCriteriaAndPaginationAfterMigration() throws Exception {
        try (var factory = Database.open("jdbc:h2:mem:search;DB_CLOSE_DELAY=-1", true, true)) {
            long[] ids = seed(factory);
            var service = new Reservations(factory);
            service.book(ids[0], ids[2], SLOT);
            assertThrows(IllegalStateException.class, () -> service.book(ids[0], ids[2], SLOT));
            assertEquals(List.of("B"), service.available(SLOT).stream().map(RoomRepository.Room::name).toList());
            assertEquals(2, service.available(new Slot(SLOT.end(), SLOT.end().plusHours(1))).size());
            var filter = new RoomRepository.Filter(null, 10, null);
            assertEquals(2, service.search(filter, 0, 1).total());
            assertEquals("A", service.search(filter, 0, 1).rooms().getFirst().name());
            assertEquals("B", service.search(filter, 1, 1).rooms().getFirst().name());
            var narrow = new RoomRepository.Filter("B", 25, SLOT);
            assertEquals(1, service.search(narrow, 0, 10).total());
        }
    }

    @Test
    void detectsStaleUpdateAndUsesFreshStateOnRetry() throws Exception {
        try (var factory = Database.open("jdbc:h2:mem:version", false, false)) {
            long[] ids = seed(factory);
            var service = new Reservations(factory);
            long id = service.book(ids[0], ids[2], SLOT);
            try (var first = factory.createEntityManager(); var second = factory.createEntityManager()) {
                first.getTransaction().begin();
                second.getTransaction().begin();
                var won = first.find(Reservation.class, id);
                var stale = second.find(Reservation.class, id);
                won.move(new Slot(START.plusHours(1), START.plusHours(2)));
                first.getTransaction().commit();
                stale.move(new Slot(START.plusHours(3), START.plusHours(4)));
                var failure = assertThrows(RuntimeException.class, () -> second.getTransaction().commit());
                assertTrue(failure instanceof OptimisticLockException
                        || failure instanceof RollbackException && failure.getCause() instanceof OptimisticLockException);
            }
            var attempts = new java.util.concurrent.atomic.AtomicInteger();
            Reservations.retry(() -> {
                if (attempts.incrementAndGet() == 1) throw new OptimisticLockException();
                service.move(id, new Slot(START.plusHours(2), START.plusHours(3)));
            });
            assertEquals(2, attempts.get());
            Database.transaction(factory, em -> {
                var reservation = em.find(Reservation.class, id);
                assertEquals(START.plusHours(2), reservation.debut);
                assertEquals(2, reservation.version);
                return null;
            });
        }
    }

    private long[] seed(jakarta.persistence.EntityManagerFactory factory) {
        return Database.transaction(factory, em -> {
            var a = new Salle("A", 20);
            var b = new Salle("B", 30);
            var user = new Utilisateur("Salma", "salma@example.test");
            var projector = new Equipement("Projecteur");
            em.persist(projector);
            a.addEquipment(projector);
            b.addEquipment(projector);
            em.persist(a);
            em.persist(b);
            em.persist(user);
            return new long[]{a.id, b.id, user.id};
        });
    }
}
