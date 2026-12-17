
package ma.bibliotheque.bean;

import jakarta.inject.Named;
import jakarta.inject.Inject;
import jakarta.faces.view.ViewScoped;
import jakarta.faces.context.FacesContext;
import jakarta.faces.application.FacesMessage;
import ma.bibliotheque.entity.Bibliothecaire;
import ma.bibliotheque.entity.Etudiant;
import ma.bibliotheque.entity.User;
import ma.bibliotheque.service.AuthentificationService;

import java.io.Serializable;

@Named
@ViewScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String email;
    private String motDePasse;

    @Inject
    private AuthentificationService authentificationService;

    @Inject
    private AuthBean authBean;

    public String connecter() {
        User utilisateur = authentificationService.authentifier(email, motDePasse);
        if (utilisateur == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Adresse e-mail ou mot de passe invalide.",
                            null));
            return null;
        }

        authBean.connecter(utilisateur);
        motDePasse = null;
        if (utilisateur instanceof Etudiant) {
            return "/etudiant/dashboard.xhtml?faces-redirect=true";
        }
        if (utilisateur instanceof Bibliothecaire) {
            return "/bibliothecaire/dashboard.xhtml?faces-redirect=true";
        }

        authBean.deconnecter();
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Type de compte non pris en charge.", null));
        return null;
    }

    public String deconnecter() {
        authBean.deconnecter();
        return "/login.xhtml?faces-redirect=true";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
}
