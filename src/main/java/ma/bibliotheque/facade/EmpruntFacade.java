package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Emprunt;

@Stateless
public class EmpruntFacade extends AbstractFacade<Emprunt> {

    public EmpruntFacade() {
        super(Emprunt.class);
    }
}