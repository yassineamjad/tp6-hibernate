package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
public class Livre extends Produit {
    private String auteur;

    protected Livre() {}

    public Livre(String label, String auteur) {
        super(label);
        this.auteur = auteur;
    }

    public String auteur() {
        return auteur;
    }
}
