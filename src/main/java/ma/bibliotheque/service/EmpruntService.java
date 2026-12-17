package ma.bibliotheque.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import ma.bibliotheque.entity.*;
import ma.bibliotheque.enums.StatutEmprunt;
import ma.bibliotheque.facade.*;

import java.time.LocalDate;
import java.util.List;

@Stateless
public class EmpruntService {

    @EJB
    private EmpruntFacade empruntFacade;

    @EJB
    private EtudiantFacade etudiantFacade;

    @EJB
    private LivreFacade livreFacade;

    @EJB
    private BibliothecaireFacade bibliothecaireFacade;

    @PersistenceContext(unitName = "BibliothequePU")
    private EntityManager em;

    // 1. Demander un emprunt
    public void demanderEmprunt(
            Long etudiantId,
            Long livreId,
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (dateDebut == null || dateFin == null
                || dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException(
                    "Les dates de l'emprunt sont invalides.");
        }

        Etudiant etudiant = etudiantFacade.find(etudiantId);
        Livre livre = livreFacade.find(livreId);

        if (etudiant == null || livre == null) {
            throw new IllegalArgumentException(
                    "Etudiant ou livre introuvable.");
        }

        Emprunt emprunt = new Emprunt(
                dateDebut, dateFin, etudiant, livre);

        emprunt.setStatut(StatutEmprunt.EN_ATTENTE);

        empruntFacade.create(emprunt);
    }

    // 2. Accepter une demande
    public void accepterEmprunt(
            Long empruntId,
            Long bibliothecaireId) {

        Emprunt emprunt = empruntFacade.find(empruntId);
        Bibliothecaire bibliothecaire =
                bibliothecaireFacade.find(bibliothecaireId);

        if (emprunt == null || bibliothecaire == null) {
            throw new IllegalArgumentException(
                    "Emprunt ou bibliothécaire introuvable.");
        }

        if (emprunt.getStatut() != StatutEmprunt.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Cette demande a déjà été traitée.");
        }

        Etudiant etudiant = emprunt.getEtudiant();
        Livre livre = emprunt.getLivre();

        // Vérifier le nombre d'emprunts actifs
        Long nombreActifs = em.createQuery(
                        "SELECT COUNT(e) FROM Emprunt e "
                                + "WHERE e.etudiant.id = :id "
                                + "AND e.statut = :statut "
                                + "AND e.rendu = false",
                        Long.class)
                .setParameter("id", etudiant.getId())
                .setParameter("statut", StatutEmprunt.ACCEPTE)
                .getSingleResult();

        if (nombreActifs >= 3) {
            throw new IllegalStateException(
                    "L'étudiant a atteint la limite de 3 emprunts actifs.");
        }

        // Vérifier le stock
        if (livre.getStock() == null || livre.getStock() <= 0) {
            throw new IllegalStateException(
                    "Ce livre n'est plus disponible.");
        }

        // Accepter l'emprunt
        emprunt.setStatut(StatutEmprunt.ACCEPTE);
        emprunt.setBibliothecaire(bibliothecaire);

        // Diminuer le stock
        livre.setStock(livre.getStock() - 1);

        livreFacade.edit(livre);
        empruntFacade.edit(emprunt);
    }

    // 3. Refuser une demande
    public void refuserEmprunt(
            Long empruntId,
            Long bibliothecaireId) {

        Emprunt emprunt = empruntFacade.find(empruntId);
        Bibliothecaire bibliothecaire =
                bibliothecaireFacade.find(bibliothecaireId);

        if (emprunt == null || bibliothecaire == null) {
            throw new IllegalArgumentException(
                    "Emprunt ou bibliothécaire introuvable.");
        }

        if (emprunt.getStatut() != StatutEmprunt.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Cette demande a déjà été traitée.");
        }

        emprunt.setStatut(StatutEmprunt.REFUSE);
        emprunt.setBibliothecaire(bibliothecaire);

        empruntFacade.edit(emprunt);
    }

    // 4. Enregistrer le retour d'un livre
    public void enregistrerRetour(Long empruntId) {

        Emprunt emprunt = empruntFacade.find(empruntId);

        if (emprunt == null) {
            throw new IllegalArgumentException(
                    "Emprunt introuvable.");
        }

        if (emprunt.getStatut() != StatutEmprunt.ACCEPTE) {
            throw new IllegalStateException(
                    "Cet emprunt n'est pas accepté.");
        }

        if (emprunt.isRendu()) {
            throw new IllegalStateException(
                    "Ce livre a déjà été retourné.");
        }

        emprunt.setRendu(true);
        emprunt.setDateRetourEffective(LocalDate.now());

        Livre livre = emprunt.getLivre();

        // Augmenter le stock
        livre.setStock(livre.getStock() + 1);

        livreFacade.edit(livre);
        empruntFacade.edit(emprunt);
    }

    // 5. Afficher tous les emprunts
    public List<Emprunt> listerTous() {
        return em.createQuery(
                        "SELECT e FROM Emprunt e "
                                + "JOIN FETCH e.etudiant "
                                + "JOIN FETCH e.livre",
                        Emprunt.class)
                .getResultList();
    }

    public List<Emprunt> listerParEtudiant(Long etudiantId) {
        if (etudiantId == null) {
            throw new IllegalArgumentException("L'identifiant étudiant est obligatoire.");
        }

        return em.createQuery(
                        "SELECT e FROM Emprunt e "
                                + "JOIN FETCH e.etudiant "
                                + "JOIN FETCH e.livre "
                                + "WHERE e.etudiant.id = :etudiantId",
                        Emprunt.class)
                .setParameter("etudiantId", etudiantId)
                .getResultList();
    }

    // 6. Rechercher un emprunt par ID
    public Emprunt trouverParId(Long id) {
        return empruntFacade.find(id);
    }
}