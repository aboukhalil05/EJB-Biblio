package ma.bibliotheque.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Etudiant;
import ma.bibliotheque.facade.EtudiantFacade;

import java.util.List;
import java.util.Locale;

@Stateless
public class EtudiantService {

    @EJB
    private EtudiantFacade etudiantFacade;

    public void ajouter(Etudiant etudiant) {
        if (etudiant.getMotDePasse() == null || etudiant.getMotDePasse().isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }
        etudiant.setEmail(normaliserEmail(etudiant.getEmail()));
        etudiant.setMotDePasse(PasswordUtil.hash(etudiant.getMotDePasse()));
        etudiantFacade.create(etudiant);
    }

    public void modifier(Etudiant etudiant) {
        Etudiant existant = etudiantFacade.find(etudiant.getId());
        if (existant == null) {
            throw new IllegalArgumentException("Étudiant introuvable.");
        }

        etudiant.setEmail(normaliserEmail(etudiant.getEmail()));
        String motDePasse = etudiant.getMotDePasse();
        if (motDePasse == null || motDePasse.isBlank()) {
            etudiant.setMotDePasse(existant.getMotDePasse());
        } else if (!PasswordUtil.isHash(motDePasse)) {
            etudiant.setMotDePasse(PasswordUtil.hash(motDePasse));
        }
        etudiantFacade.edit(etudiant);
    }

    public void supprimer(Long id) {
        Etudiant etudiant = etudiantFacade.find(id);

        if (etudiant != null) {
            etudiantFacade.remove(etudiant);
        }
    }

    public Etudiant trouverParId(Long id) {
        return etudiantFacade.find(id);
    }

    public List<Etudiant> listerTous() {
        return etudiantFacade.findAll();
    }

    private String normaliserEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'adresse e-mail est obligatoire.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}