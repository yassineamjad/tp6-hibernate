package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("voiture")
public class Voiture extends Vehicule {
    private int nombrePortes;

    protected Voiture() {}

    public Voiture(String label, int nombrePortes) {
        super(label);
        this.nombrePortes = nombrePortes;
    }

    public int nombrePortes() {
        return nombrePortes;
    }
}
