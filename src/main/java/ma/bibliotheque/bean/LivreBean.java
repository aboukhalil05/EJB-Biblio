
package ma.bibliotheque.bean;

import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.faces.view.ViewScoped;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;

import ma.bibliotheque.entity.Livre;
import ma.bibliotheque.entity.Auteur;
import ma.bibliotheque.entity.Categorie;

import ma.bibliotheque.service.LivreService;
import ma.bibliotheque.service.AuteurService;
import ma.bibliotheque.service.CategorieService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class LivreBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private LivreService livreService;

    @Inject
    private AuteurService auteurService;

    @Inject
    private CategorieService categorieService;

    private Livre livre;
    private List<Livre> livres;
    private List<Auteur> auteurs;
    private List<Categorie> categories;

    private Long auteurId;
    private Long categorieId;

    @PostConstruct
    public void init() {
        livre = new Livre();
        chargerDonnees();
    }

    public void chargerDonnees() {
        livres = livreService.listerAvecRelations();
        auteurs = auteurService.listerTous();
        categories = categorieService.listerTous();
    }

    public void enregistrer() {
        try {
            Auteur auteur = auteurService.trouverParId(auteurId);
            Categorie categorie =
                    categorieService.trouverParId(categorieId);

            if (auteur == null || categorie == null) {
                throw new IllegalArgumentException(
                        "Veuillez sélectionner un auteur et une catégorie.");
            }

            livre.setAuteur(auteur);
            livre.setCategorie(categorie);

            if (livre.getId() == null) {
                livreService.ajouter(livre);
            } else {
                livreService.modifier(livre);
            }

            nouveau();
            chargerDonnees();

            message("Livre enregistré avec succès.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    public void modifier(Livre l) {
        livre = l;
        auteurId = l.getAuteur().getId();
        categorieId = l.getCategorie().getId();
    }

    public void supprimer(Long id) {
        try {
            livreService.supprimer(id);
            chargerDonnees();
            message("Livre supprimé avec succès.");
        } catch (Exception e) {
            messageErreur("Impossible de supprimer ce livre : " + e.getMessage());
        }
    }

    public void nouveau() {
        livre = new Livre();
        auteurId = null;
        categorieId = null;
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

    public Livre getLivre() {
        return livre;
    }

    public void setLivre(Livre livre) {
        this.livre = livre;
    }

    public List<Livre> getLivres() {
        return livres;
    }

    public List<Auteur> getAuteurs() {
        return auteurs;
    }

    public List<Categorie> getCategories() {
        return categories;
    }

    public Long getAuteurId() {
        return auteurId;
    }

    public void setAuteurId(Long auteurId) {
        this.auteurId = auteurId;
    }

    public Long getCategorieId() {
        return categorieId;
    }

    public void setCategorieId(Long categorieId) {
        this.categorieId = categorieId;
    }
}
