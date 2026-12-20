package edu.mlia.library;

import jakarta.persistence.*;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity(name = "LivreBibliotheque")
@NamedEntityGraph(name = "Livre.auteur", attributeNodes = @NamedAttributeNode("auteur"))
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Livre {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Auteur auteur;

    protected Livre() {}

    public Livre(String titre, Auteur auteur) {
        this.titre = titre;
        this.auteur = auteur;
    }

    public Long id() { return id; }

    public String description() { return titre + " — " + auteur.nom(); }
}
