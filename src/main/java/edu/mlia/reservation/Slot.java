package edu.mlia.reservation;

import java.time.LocalDateTime;
import java.util.Objects;

public record Slot(LocalDateTime start, LocalDateTime end) {
    public Slot {
        Objects.requireNonNull(start, "Début obligatoire.");
        Objects.requireNonNull(end, "Fin obligatoire.");
        if (!start.isBefore(end)) throw new IllegalArgumentException("La fin doit suivre le début.");
    }
}
