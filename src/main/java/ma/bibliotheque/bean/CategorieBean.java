
package ma.bibliotheque.bean;

import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.faces.view.ViewScoped;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;

import ma.bibliotheque.entity.Categorie;
import ma.bibliotheque.service.CategorieService;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class CategorieBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private CategorieService categorieService;

    private Categorie categorie;
    private List<Categorie> categories;

    @PostConstruct
    public void init() {
        categorie = new Categorie();
        chargerCategories();
    }

    public void chargerCategories() {
        categories = categorieService.listerTous();
    }

    public void enregistrer() {
        try {
            if (categorie.getId() == null) {
                categorieService.ajouter(categorie);
            } else {
                categorieService.modifier(categorie);
            }

            categorie = new Categorie();
            chargerCategories();
            message("Catégorie enregistrée avec succès.");

        } catch (Exception e) {
            messageErreur("Erreur : " + e.getMessage());
        }
    }

    public void modifier(Categorie c) {
        categorie = c;
    }

    public void supprimer(Long id) {
        try {
            categorieService.supprimer(id);
            chargerCategories();
            message("Catégorie supprimée avec succès.");
        } catch (Exception e) {
            messageErreur("Impossible de supprimer cette catégorie : " + e.getMessage());
        }
    }

    public void nouveau() {
        categorie = new Categorie();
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

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public List<Categorie> getCategories() {
        return categories;
    }
}
