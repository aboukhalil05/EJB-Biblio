package ma.bibliotheque.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Auteur;
import ma.bibliotheque.facade.AuteurFacade;

import java.util.List;

@Stateless
public class AuteurService {

    @EJB
    private AuteurFacade auteurFacade;

    public void ajouter(Auteur auteur) {
        auteurFacade.create(auteur);
    }

    public void modifier(Auteur auteur) {
        auteurFacade.edit(auteur);
    }

    public void supprimer(Long id) {
        Auteur auteur = auteurFacade.find(id);

        if (auteur != null) {
            auteurFacade.remove(auteur);
        }
    }

    public Auteur trouverParId(Long id) {
        return auteurFacade.find(id);
    }

    public List<Auteur> listerTous() {
        return auteurFacade.findAll();
    }
}