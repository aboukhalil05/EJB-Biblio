
package ma.bibliotheque.bean;

import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.faces.view.ViewScoped;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;

import ma.bibliotheque.entity.Etudiant;
import ma.bibliotheque.service.EtudiantService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class EtudiantBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private EtudiantService etudiantService;

    @Inject
    private AuthBean authBean;

    private Etudiant etudiant;
    private List<Etudiant> etudiants;

    @PostConstruct
    public void init() {
        etudiant = new Etudiant();
        AuthBean.UtilisateurConnecte utilisateur = authBean.getUtilisateur();
        if (utilisateur != null && authBean.isEtudiant()) {
            etudiant = etudiantService.trouverParId(utilisateur.getId());
        }
        chargerEtudiants();
    }

    public void chargerEtudiants() {
        if (authBean.isBibliothecaire()) {
            etudiants = etudiantService.listerTous();
        } else if (authBean.isEtudiant()) {
            etudiants = etudiant == null ? List.of() : List.of(etudiant);
        } else {
            etudiants = List.of();
        }
    }

    public void enregistrer() {
        try {
            if (etudiant.getId() == null) {
                etudiantService.ajouter(etudiant);
            } else {
                etudiantService.modifier(etudiant);
            }

            etudiant = new Etudiant();
            chargerEtudiants();
            message("Étudiant enregistré avec succès.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    public void modifier(Etudiant e) {
        etudiant = e;
    }

    public void supprimer(Long id) {
        try {
            etudiantService.supprimer(id);
            chargerEtudiants();
            message("Étudiant supprimé avec succès.");
        } catch (Exception e) {
            messageErreur("Impossible de supprimer cet étudiant : " + e.getMessage());
        }
    }

    public void nouveau() {
        etudiant = new Etudiant();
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

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public List<Etudiant> getEtudiants() {
        return etudiants;
    }
}
