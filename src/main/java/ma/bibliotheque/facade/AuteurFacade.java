
package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Auteur;

@Stateless
public class AuteurFacade extends AbstractFacade<Auteur> {

    public AuteurFacade() {
        super(Auteur.class);
    }
}
