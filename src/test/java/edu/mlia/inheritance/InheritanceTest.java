package edu.mlia.inheritance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InheritanceTest {
    @Test
    void storesAndQueriesAllStrategies() {
        try (var factory = Persistence.createEntityManagerFactory("inheritance");
             var em = factory.createEntityManager()) {
            em.getTransaction().begin();
            var voiture = new Voiture("Renault", 5);
            var moto = new Moto("Honda", true);
            var dev = new Developpeur("Salma", "Java");
            var manager = new Manager("Kamal", 3);
            var electronique = new Electronique("Écran", 2);
            var livre = new Livre("JPA", "Équipe MLIA");
            for (Object item : List.of(voiture, moto, dev, manager, electronique, livre)) {
                em.persist(item);
            }
            em.getTransaction().commit();
            em.clear();

            assertEquals(2, count(em, "Vehicule"));
            assertEquals(2, count(em, "Employe"));
            assertEquals(2, count(em, "Produit"));
            assertEquals(5, em.find(Voiture.class, voiture.id()).nombrePortes());
            assertTrue(em.find(Moto.class, moto.id()).sidecar());
            assertEquals("Java", em.find(Developpeur.class, dev.id()).langage());
            assertEquals("Kamal", em.find(Manager.class, manager.id()).label());
            assertEquals(2, em.find(Electronique.class, electronique.id()).garantie());
            assertEquals("Équipe MLIA", em.find(Livre.class, livre.id()).auteur());

            assertEquals(2, rowCount(em, "vehicule"));
            assertEquals(2, rowCount(em, "employe"));
            assertEquals(1, rowCount(em, "developpeur"));
            assertEquals(1, rowCount(em, "livre"));
            assertEquals(1, rowCount(em, "electronique"));

            em.getTransaction().begin();
            em.remove(em.find(Moto.class, moto.id()));
            em.remove(em.find(Manager.class, manager.id()));
            em.remove(em.find(Livre.class, livre.id()));
            em.getTransaction().commit();
            assertEquals(1, count(em, "Vehicule"));
            assertEquals(1, count(em, "Employe"));
            assertEquals(1, count(em, "Produit"));
        }
    }

    private long count(EntityManager em, String entity) {
        return em.createQuery("select count(e) from " + entity + " e", Long.class).getSingleResult();
    }

    private long rowCount(EntityManager em, String table) {
        return ((Number) em.createNativeQuery("select count(*) from " + table).getSingleResult()).longValue();
    }
}
