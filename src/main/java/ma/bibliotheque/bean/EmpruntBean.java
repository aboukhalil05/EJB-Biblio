
package ma.bibliotheque.bean;

import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.faces.view.ViewScoped;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;

import ma.bibliotheque.entity.Emprunt;
import ma.bibliotheque.service.EmpruntService;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Named
@ViewScoped
public class EmpruntBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EmpruntService empruntService;

    @Inject
    private AuthBean authBean;

    private List<Emprunt> emprunts;
    private Long etudiantId;
    private Long livreId;
    private Long empruntId;

    private LocalDate dateDebut;
    private LocalDate dateFin;

    @PostConstruct
    public void init() {
        dateDebut = LocalDate.now();
        dateFin = LocalDate.now().plusDays(14);
        chargerEmprunts();
    }

    public void chargerEmprunts() {
        AuthBean.UtilisateurConnecte utilisateur = authBean.getUtilisateur();
        if (utilisateur != null && authBean.isEtudiant()) {
            emprunts = empruntService.listerParEtudiant(utilisateur.getId());
        } else if (utilisateur != null && authBean.isBibliothecaire()) {
            emprunts = empruntService.listerTous();
        } else {
            emprunts = List.of();
        }
    }

    // Demande d'emprunt par un étudiant
    public void demanderEmprunt() {
        try {
            AuthBean.UtilisateurConnecte utilisateur = authBean.getUtilisateur();
            if (utilisateur == null || !authBean.isEtudiant()) {
                throw new IllegalStateException(
                        "Seul un étudiant connecté peut demander un emprunt.");
            }
            empruntService.demanderEmprunt(
                    utilisateur.getId(),
                    livreId,
                    dateDebut,
                    dateFin
            );

            viderFormulaire();
            chargerEmprunts();

            message("Demande d'emprunt envoyée avec succès.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    // Acceptation par un bibliothécaire
    public void accepter(Long id) {
        try {
            empruntService.accepterEmprunt(id, getBibliothecaireConnecteId());
            chargerEmprunts();

            message("Demande acceptée avec succès.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    // Refus par un bibliothécaire
    public void refuser(Long id) {
        try {
            empruntService.refuserEmprunt(id, getBibliothecaireConnecteId());
            chargerEmprunts();

            message("Demande refusée.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    // Retour d'un livre
    public void enregistrerRetour(Long id) {
        try {
            getBibliothecaireConnecteId();
            empruntService.enregistrerRetour(id);
            chargerEmprunts();

            message("Retour du livre enregistré avec succès.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    public Emprunt trouverParId(Long id) {
        return empruntService.trouverParId(id);
    }

    private Long getBibliothecaireConnecteId() {
        AuthBean.UtilisateurConnecte utilisateur = authBean.getUtilisateur();
        if (utilisateur == null || !authBean.isBibliothecaire()) {
            throw new IllegalStateException(
                    "Un bibliothécaire connecté est requis pour traiter les emprunts.");
        }
        return utilisateur.getId();
    }

    public void viderFormulaire() {
        etudiantId = null;
        livreId = null;
        dateDebut = LocalDate.now();
        dateFin = LocalDate.now().plusDays(14);
    }

    private void message(String texte) {
        FacesContext.getCurrentInstance().addMessage(null,
                new jakarta.faces.application.FacesMessage(texte));
    }

    private void messageErreur(String texte) {
        FacesContext.getCurrentInstance().addMessage(null,
                new jakarta.faces.application.FacesMessage(
                        jakarta.faces.application.FacesMessage.SEVERITY_ERROR,
                        texte, null));
    }

    public List<Emprunt> getEmprunts() {
        return emprunts;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public Long getLivreId() {
        return livreId;
    }

    public void setLivreId(Long livreId) {
        this.livreId = livreId;
    }

    public Long getEmpruntId() {
        return empruntId;
    }

    public void setEmpruntId(Long empruntId) {
        this.empruntId = empruntId;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }
}
