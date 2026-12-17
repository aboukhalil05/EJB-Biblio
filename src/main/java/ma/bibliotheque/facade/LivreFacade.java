package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Livre;

import java.util.List;

@Stateless
public class LivreFacade extends AbstractFacade<Livre> {

    public LivreFacade() {
        super(Livre.class);
    }

    public List<Livre> trouverTousAvecRelations() {
        return em.createQuery(
                "SELECT l FROM Livre l "
                        + "LEFT JOIN FETCH l.auteur "
                        + "LEFT JOIN FETCH l.categorie",
                Livre.class
        ).getResultList();
    }
}