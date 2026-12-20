package edu.mlia.inheritance;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("moto")
public class Moto extends Vehicule {
    private boolean sidecar;

    protected Moto() {}

    public Moto(String label, boolean sidecar) {
        super(label);
        this.sidecar = sidecar;
    }

    public boolean sidecar() {
        return sidecar;
    }
}
