package ma.bibliotheque.service;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import ma.bibliotheque.entity.User;

import java.util.List;

@Stateless
public class AuthentificationService {

    @PersistenceContext(unitName = "BibliothequePU")
    private EntityManager em;

    public User authentifier(String email, String motDePasse) {
        if (email == null || email.isBlank()
                || motDePasse == null || motDePasse.isEmpty()) {
            return null;
        }

        TypedQuery<User> query = em.createQuery(
                "SELECT u FROM User u WHERE LOWER(u.email) = :email",
                User.class);
        query.setParameter("email", email.trim().toLowerCase(java.util.Locale.ROOT));
        List<User> utilisateurs = query.getResultList();

        if (utilisateurs.size() != 1) {
            return null;
        }

        User utilisateur = utilisateurs.get(0);
        String motDePasseStocke = utilisateur.getMotDePasse();
        if (!PasswordUtil.verifier(motDePasse, motDePasseStocke)) {
            return null;
        }

        if (!PasswordUtil.isHash(motDePasseStocke)) {
            utilisateur.setMotDePasse(PasswordUtil.hash(motDePasse));
            em.merge(utilisateur);
        }

        return utilisateur;
    }
}
