package edu.mlia.library;

import jakarta.persistence.*;
import java.util.Map;
import org.hibernate.SessionFactory;

public final class CacheDemo {
    record Result(long lazy, long join, long graph, long cacheMissSql, long cacheHitSql, long hits) {}

    public static void main(String[] args) throws Exception {
        Result result = run();
        System.out.printf("Lazy : %d SQL%nJOIN FETCH : %d SQL%nEntityGraph : %d SQL%n"
                        + "Cache froid : %d SQL%nCache chaud : %d SQL, %d accès au cache%n",
                result.lazy(), result.join(), result.graph(), result.cacheMissSql(), result.cacheHitSql(), result.hits());
    }

    static Result run() throws Exception {
        long lazy;
        long join;
        long graph;
        try (var factory = open(false)) {
            seed(factory);
            lazy = count(factory, "select l from LivreBibliotheque l", false);
            join = count(factory, "select l from LivreBibliotheque l join fetch l.auteur", false);
            graph = count(factory, "select l from LivreBibliotheque l", true);
        }
        try (var factory = open(true)) {
            long livreId = seed(factory);
            factory.getCache().evictAll();
            var stats = factory.unwrap(SessionFactory.class).getStatistics();
            stats.clear();
            load(factory, livreId);
            long miss = stats.getPrepareStatementCount();
            stats.clear();
            load(factory, livreId);
            return new Result(lazy, join, graph, miss, stats.getPrepareStatementCount(),
                    stats.getSecondLevelCacheHitCount());
        }
    }

    private static EntityManagerFactory open(boolean cache) throws Exception {
        return Persistence.createEntityManagerFactory("library", Map.of(
                "hibernate.cache.use_second_level_cache", cache,
                "hibernate.javax.cache.uri", CacheDemo.class.getResource("/ehcache.xml").toURI().toString()));
    }

    private static long seed(EntityManagerFactory factory) {
        try (var em = factory.createEntityManager()) {
            em.getTransaction().begin();
            Livre first = null;
            for (int i = 1; i <= 6; i++) {
                var author = new Auteur("Auteur " + i);
                em.persist(author);
                var book = new Livre("Livre " + i, author);
                em.persist(book);
                if (first == null) first = book;
            }
            em.getTransaction().commit();
            return first.id();
        }
    }

    private static long count(EntityManagerFactory factory, String jpql, boolean graph) {
        var stats = factory.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        try (var em = factory.createEntityManager()) {
            var query = em.createQuery(jpql, Livre.class);
            if (graph) query.setHint("jakarta.persistence.fetchgraph", em.getEntityGraph("Livre.auteur"));
            query.getResultList().forEach(Livre::description);
        }
        return stats.getPrepareStatementCount();
    }

    private static void load(EntityManagerFactory factory, long id) {
        try (var em = factory.createEntityManager()) {
            em.find(Livre.class, id).description();
        }
    }
}
