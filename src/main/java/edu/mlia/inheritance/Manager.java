package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
public class Manager extends Employe {
    private int nombreEquipes;

    protected Manager() {}

    public Manager(String label, int nombreEquipes) {
        super(label);
        this.nombreEquipes = nombreEquipes;
    }

    public int nombreEquipes() {
        return nombreEquipes;
    }
}
