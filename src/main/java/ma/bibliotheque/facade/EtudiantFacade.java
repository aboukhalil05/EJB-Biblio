package ma.bibliotheque.facade;

import jakarta.ejb.Stateless;
import ma.bibliotheque.entity.Etudiant;

@Stateless
public class EtudiantFacade extends AbstractFacade<Etudiant> {

    public EtudiantFacade() {
        super(Etudiant.class);
    }
}