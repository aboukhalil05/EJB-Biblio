
package ma.bibliotheque.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bibliothecaires")
@PrimaryKeyJoinColumn(name = "id")
public class Bibliothecaire extends User {

    @Column(name = "matricule", nullable = false, unique = true, length = 50)
    private String matricule;

    public Bibliothecaire() {
        super();
    }

    public Bibliothecaire(String nom, String email, String motDePasse, String matricule) {
        super(nom, email, motDePasse);
        this.matricule = matricule;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }
}
