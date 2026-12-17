package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Bibliothecaire;

@Stateless
public class BibliothecaireFacade extends AbstractFacade<Bibliothecaire> {

    public BibliothecaireFacade() {
        super(Bibliothecaire.class);
    }
}