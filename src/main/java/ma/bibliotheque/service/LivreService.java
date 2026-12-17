package ma.bibliotheque.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Livre;
import ma.bibliotheque.facade.LivreFacade;

import java.util.List;

@Stateless
public class LivreService {

    @EJB
    private LivreFacade livreFacade;

    public void ajouter(Livre livre) {
        livreFacade.create(livre);
    }

    public void modifier(Livre livre) {
        livreFacade.edit(livre);
    }

    public void supprimer(Long id) {
        Livre livre = livreFacade.find(id);

        if (livre != null) {
            livreFacade.remove(livre);
        }
    }

    public Livre trouverParId(Long id) {
        return livreFacade.find(id);
    }

    public List<Livre> listerTous() {
        return livreFacade.findAll();
    }

    public List<Livre> listerAvecRelations() {
        return livreFacade.trouverTousAvecRelations();
    }
}