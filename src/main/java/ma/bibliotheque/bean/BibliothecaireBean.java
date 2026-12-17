
package ma.bibliotheque.bean;

import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.faces.view.ViewScoped;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;

import ma.bibliotheque.entity.Bibliothecaire;
import ma.bibliotheque.service.BibliothecaireService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class BibliothecaireBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private BibliothecaireService bibliothecaireService;

    private Bibliothecaire bibliothecaire;
    private List<Bibliothecaire> bibliothecaires;

    @PostConstruct
    public void init() {
        bibliothecaire = new Bibliothecaire();
        chargerBibliothecaires();
    }

    public void chargerBibliothecaires() {
        bibliothecaires = bibliothecaireService.listerTous();
    }

    public void enregistrer() {
        try {
            if (bibliothecaire.getId() == null) {
                bibliothecaireService.ajouter(bibliothecaire);
            } else {
                bibliothecaireService.modifier(bibliothecaire);
            }

            bibliothecaire = new Bibliothecaire();
            chargerBibliothecaires();
            message("Bibliothécaire enregistré avec succès.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    public void modifier(Bibliothecaire b) {
        bibliothecaire = b;
    }

    public void supprimer(Long id) {
        try {
            bibliothecaireService.supprimer(id);
            chargerBibliothecaires();
            message("Bibliothécaire supprimé avec succès.");
        } catch (Exception e) {
            messageErreur("Impossible de supprimer ce bibliothécaire : " + e.getMessage());
        }
    }

    public void nouveau() {
        bibliothecaire = new Bibliothecaire();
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

    public Bibliothecaire getBibliothecaire() {
        return bibliothecaire;
    }

    public void setBibliothecaire(Bibliothecaire bibliothecaire) {
        this.bibliothecaire = bibliothecaire;
    }

    public List<Bibliothecaire> getBibliothecaires() {
        return bibliothecaires;
    }
}
