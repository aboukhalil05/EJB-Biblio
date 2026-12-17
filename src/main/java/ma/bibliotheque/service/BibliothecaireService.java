package ma.bibliotheque.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Bibliothecaire;
import ma.bibliotheque.facade.BibliothecaireFacade;

import java.util.List;
import java.util.Locale;

@Stateless
public class BibliothecaireService {

    @EJB
    private BibliothecaireFacade bibliothecaireFacade;

    public void ajouter(Bibliothecaire bibliothecaire) {
        if (bibliothecaire.getMotDePasse() == null
                || bibliothecaire.getMotDePasse().isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }
        bibliothecaire.setEmail(normaliserEmail(bibliothecaire.getEmail()));
        bibliothecaire.setMotDePasse(PasswordUtil.hash(bibliothecaire.getMotDePasse()));
        bibliothecaireFacade.create(bibliothecaire);
    }

    public void modifier(Bibliothecaire bibliothecaire) {
        Bibliothecaire existant = bibliothecaireFacade.find(bibliothecaire.getId());
        if (existant == null) {
            throw new IllegalArgumentException("Bibliothécaire introuvable.");
        }

        bibliothecaire.setEmail(normaliserEmail(bibliothecaire.getEmail()));
        String motDePasse = bibliothecaire.getMotDePasse();
        if (motDePasse == null || motDePasse.isBlank()) {
            bibliothecaire.setMotDePasse(existant.getMotDePasse());
        } else if (!PasswordUtil.isHash(motDePasse)) {
            bibliothecaire.setMotDePasse(PasswordUtil.hash(motDePasse));
        }
        bibliothecaireFacade.edit(bibliothecaire);
    }

    public void supprimer(Long id) {
        Bibliothecaire b = bibliothecaireFacade.find(id);

        if (b != null) {
            bibliothecaireFacade.remove(b);
        }
    }

    public Bibliothecaire trouverParId(Long id) {
        return bibliothecaireFacade.find(id);
    }

    public List<Bibliothecaire> listerTous() {
        return bibliothecaireFacade.findAll();
    }

    private String normaliserEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'adresse e-mail est obligatoire.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}