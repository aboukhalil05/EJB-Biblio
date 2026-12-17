package ma.bibliotheque.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Categorie;
import ma.bibliotheque.facade.CategorieFacade;

import java.util.List;

@Stateless
public class CategorieService {

    @EJB
    private CategorieFacade categorieFacade;

    public void ajouter(Categorie categorie) {
        categorieFacade.create(categorie);
    }

    public void modifier(Categorie categorie) {
        categorieFacade.edit(categorie);
    }

    public void supprimer(Long id) {
        Categorie categorie = categorieFacade.find(id);

        if (categorie != null) {
            categorieFacade.remove(categorie);
        }
    }

    public Categorie trouverParId(Long id) {
        return categorieFacade.find(id);
    }

    public List<Categorie> listerTous() {
        return categorieFacade.findAll();
    }
}