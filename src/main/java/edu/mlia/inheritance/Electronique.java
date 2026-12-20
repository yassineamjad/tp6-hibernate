package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
public class Electronique extends Produit {
    private int garantie;

    protected Electronique() {}

    public Electronique(String label, int garantie) {
        super(label);
        this.garantie = garantie;
    }

    public int garantie() {
        return garantie;
    }
}
