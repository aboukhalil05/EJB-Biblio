
package ma.bibliotheque.bean;

import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.faces.view.ViewScoped;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;

import ma.bibliotheque.entity.Auteur;
import ma.bibliotheque.service.AuteurService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class AuteurBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AuteurService auteurService;

    private Auteur auteur;
    private List<Auteur> auteurs;

    @PostConstruct
    public void init() {
        auteur = new Auteur();
        chargerAuteurs();
    }

    public void chargerAuteurs() {
        auteurs = auteurService.listerTous();
    }

    public void enregistrer() {
        try {
            if (auteur.getId() == null) {
                auteurService.ajouter(auteur);
            } else {
                auteurService.modifier(auteur);
            }

            auteur = new Auteur();
            chargerAuteurs();
            message("Auteur enregistré avec succès.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    public void modifier(Auteur a) {
        auteur = a;
    }

    public void supprimer(Long id) {
        try {
            auteurService.supprimer(id);
            chargerAuteurs();
            message("Auteur supprimé avec succès.");
        } catch (Exception e) {
            messageErreur("Impossible de supprimer cet auteur : " + e.getMessage());
        }
    }

    public void nouveau() {
        auteur = new Auteur();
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

    public Auteur getAuteur() {
        return auteur;
    }

    public void setAuteur(Auteur auteur) {
        this.auteur = auteur;
    }

    public List<Auteur> getAuteurs() {
        return auteurs;
    }
}
