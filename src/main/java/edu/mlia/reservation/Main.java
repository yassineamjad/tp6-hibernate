package edu.mlia.reservation;

import java.time.LocalDateTime;
import org.hibernate.SessionFactory;

public class Main {
    public static void main(String[] args) throws Exception {
        String url = args.length == 0 ? "jdbc:h2:mem:capstone;DB_CLOSE_DELAY=-1" : args[0];
        try (var factory = Database.open(url, true, true)) {
            var service = new Reservations(factory);
            long[] ids = Database.transaction(factory, em -> {
                String suffix = java.util.UUID.randomUUID().toString().substring(0, 8);
                var laptop = new Equipement("Poste de travail " + suffix);
                var user = new Utilisateur("Salma", suffix + "@example.test");
                em.persist(laptop);
                em.persist(user);
                var rooms = new long[36];
                rooms[0] = user.id;
                for (int i = 1; i < rooms.length; i++) {
                    var room = new Salle("Salle " + i + " " + suffix, 10 + 2 * i);
                    if (i % 3 == 0) room.addEquipment(laptop);
                    em.persist(room);
                    rooms[i] = room.id;
                }
                return rooms;
            });
            var time = LocalDateTime.of(2026, 9, 12, 9, 0);
            var slot = new Slot(time, time.plusHours(2));
            for (int i = 1; i < ids.length; i += 2) service.book(ids[i], ids[0], slot);
            var stats = factory.unwrap(SessionFactory.class).getStatistics();
            stats.clear();
            long clock = System.nanoTime();
            var free = service.available(slot);
            System.out.printf("JPQL : %d salles libres, %d requêtes, %.2f ms%n", free.size(),
                    stats.getPrepareStatementCount(), (System.nanoTime() - clock) / 1_000_000.0);
            stats.clear();
            clock = System.nanoTime();
            var page = service.search(new RoomRepository.Filter("Salle", 20, slot), 0, 5);
            System.out.printf("Criteria : %d/%d résultats, %d requêtes, %.2f ms%n", page.rooms().size(),
                    page.total(), stats.getPrepareStatementCount(), (System.nanoTime() - clock) / 1_000_000.0);
            try {
                service.book(ids[1], ids[0], slot);
                throw new AssertionError("Une réservation concurrente aurait dû être refusée.");
            } catch (IllegalStateException expected) {
                System.out.println(expected.getMessage());
            }
        }
    }
}
