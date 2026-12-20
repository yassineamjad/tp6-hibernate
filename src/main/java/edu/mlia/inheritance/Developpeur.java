package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
public class Developpeur extends Employe {
    private String langage;

    protected Developpeur() {}

    public Developpeur(String label, String langage) {
        super(label);
        this.langage = langage;
    }

    public String langage() {
        return langage;
    }
}
