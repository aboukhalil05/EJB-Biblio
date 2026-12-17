package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Categorie;

@Stateless
public class CategorieFacade extends AbstractFacade<Categorie> {

    public CategorieFacade() {
        super(Categorie.class);
    }
}