package edu.mlia.reservation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class RoomRepository {
    record Room(long id, String name, int capacity) {}
    record Filter(String name, Integer minimumCapacity, Slot slot) {}
    record Page(List<Room> rooms, long total, int page, int size) {}

    List<Room> available(EntityManager em, Slot slot) {
        return em.createQuery("""
                select s from Salle s
                where not exists (select r.id from Reservation r
                    where r.salle = s and r.debut < :fin and r.fin > :debut)
                order by s.nom, s.id
                """, Salle.class).setParameter("debut", slot.start()).setParameter("fin", slot.end())
                .getResultList().stream().map(RoomRepository::view).toList();
    }

    Page find(EntityManager em, Filter filter, int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new IllegalArgumentException("Page positive ou nulle et taille comprise entre 1 et 100.");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        var query = cb.createQuery(Salle.class);
        var salle = query.from(Salle.class);
        query.select(salle).where(predicates(cb, query, salle, filter))
                .orderBy(cb.asc(salle.get("nom")), cb.asc(salle.get("id")));
        var results = em.createQuery(query).setFirstResult(Math.multiplyExact(page, size))
                .setMaxResults(size).getResultList().stream().map(RoomRepository::view).toList();
        var count = cb.createQuery(Long.class);
        var countRoot = count.from(Salle.class);
        count.select(cb.count(countRoot)).where(predicates(cb, count, countRoot, filter));
        return new Page(results, em.createQuery(count).getSingleResult(), page, size);
    }

    private Predicate[] predicates(CriteriaBuilder cb, jakarta.persistence.criteria.CriteriaQuery<?> query,
                                   Root<Salle> salle, Filter filter) {
        List<Predicate> clauses = new ArrayList<>();
        if (filter.name() != null && !filter.name().isBlank()) {
            String literal = filter.name().strip().toLowerCase(Locale.ROOT)
                    .replace("!", "!!").replace("%", "!%").replace("_", "!_");
            clauses.add(cb.like(cb.lower(salle.get("nom")), "%" + literal + "%", '!'));
        }
        if (filter.minimumCapacity() != null)
            clauses.add(cb.ge(salle.get("capacite"), filter.minimumCapacity()));
        if (filter.slot() != null) {
            var subquery = query.subquery(Long.class);
            var reservation = subquery.from(Reservation.class);
            subquery.select(reservation.get("id")).where(
                    cb.equal(reservation.get("salle"), salle),
                    cb.lessThan(reservation.<LocalDateTime>get("debut"), filter.slot().end()),
                    cb.greaterThan(reservation.<LocalDateTime>get("fin"), filter.slot().start()));
            clauses.add(cb.not(cb.exists(subquery)));
        }
        return clauses.toArray(Predicate[]::new);
    }

    private static Room view(Salle salle) {
        return new Room(salle.id, salle.nom, salle.capacite);
    }
}
