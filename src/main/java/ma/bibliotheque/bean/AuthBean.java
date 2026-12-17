package ma.bibliotheque.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import ma.bibliotheque.entity.Bibliothecaire;
import ma.bibliotheque.entity.Etudiant;
import ma.bibliotheque.entity.User;

import java.io.Serializable;
import java.util.Map;

@Named
@SessionScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String SESSION_USER_KEY =
            AuthBean.class.getName() + ".user";

    public void connecter(User user) {
        String role;
        if (user instanceof Etudiant) {
            role = "ETUDIANT";
        } else if (user instanceof Bibliothecaire) {
            role = "BIBLIOTHECAIRE";
        } else {
            throw new IllegalArgumentException(
                    "Type d'utilisateur non pris en charge.");
        }

        FacesContext context = FacesContext.getCurrentInstance();
        HttpServletRequest request =
                (HttpServletRequest) context.getExternalContext().getRequest();
        request.changeSessionId();

        getSessionUsers().put(
                SESSION_USER_KEY,
                new UtilisateurConnecte(
                        user.getId(),
                        user.getNom(),
                        user.getEmail(),
                        role
                )
        );
    }

    public void deconnecter() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
    }

    public UtilisateurConnecte getUtilisateur() {
        Object utilisateur = getSessionUsers().get(SESSION_USER_KEY);
        return utilisateur instanceof UtilisateurConnecte
                ? (UtilisateurConnecte) utilisateur
                : null;
    }

    public boolean isConnecte() {
        return getUtilisateur() != null;
    }

    public boolean isEtudiant() {
        UtilisateurConnecte utilisateur = getUtilisateur();
        return utilisateur != null && "ETUDIANT".equals(utilisateur.getRole());
    }

    public boolean isBibliothecaire() {
        UtilisateurConnecte utilisateur = getUtilisateur();
        return utilisateur != null && "BIBLIOTHECAIRE".equals(utilisateur.getRole());
    }

    private Map<String, Object> getSessionUsers() {
        return FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
    }

    public static final class UtilisateurConnecte implements Serializable {

        private static final long serialVersionUID = 1L;

        private final Long id;
        private final String nom;
        private final String email;
        private final String role;

        private UtilisateurConnecte(Long id, String nom, String email, String role) {
            this.id = id;
            this.nom = nom;
            this.email = email;
            this.role = role;
        }

        public Long getId() {
            return id;
        }

        public String getNom() {
            return nom;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }
    }
}
