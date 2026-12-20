package edu.mlia.reservation;

import jakarta.persistence.*;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

final class Database {
    private Database() {}

    static EntityManagerFactory open(String url, boolean cache, boolean migrate) throws Exception {
        Map<String, Object> settings = new HashMap<>();
        settings.put("jakarta.persistence.jdbc.url", url);
        settings.put("hibernate.cache.use_second_level_cache", cache);
        settings.put("hibernate.javax.cache.uri", Database.class.getResource("/ehcache.xml").toURI().toString());
        if (migrate) {
            applyMigration(url);
            settings.put("hibernate.hbm2ddl.auto", "validate");
        }
        return Persistence.createEntityManagerFactory("reservation", settings);
    }

    private static void applyMigration(String url) throws Exception {
        try (var migration = Database.class.getResourceAsStream("/db/V1__reservation.sql");
             var connection = DriverManager.getConnection(url, "sa", "");
             var statement = connection.createStatement()) {
            if (migration == null) throw new IllegalStateException("Migration SQL introuvable.");
            for (String operation : new String(migration.readAllBytes(), StandardCharsets.UTF_8).split(";")) {
                if (!operation.isBlank()) statement.execute(operation);
            }
        }
    }

    static <T> T transaction(EntityManagerFactory factory, Function<EntityManager, T> work) {
        try (var manager = factory.createEntityManager()) {
            var tx = manager.getTransaction();
            tx.begin();
            try {
                T result = work.apply(manager);
                tx.commit();
                return result;
            } catch (RuntimeException exception) {
                if (tx.isActive()) tx.rollback();
                throw exception;
            }
        }
    }
}
