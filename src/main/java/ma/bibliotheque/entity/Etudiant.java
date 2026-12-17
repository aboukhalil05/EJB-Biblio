
package ma.bibliotheque.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "etudiants")
@PrimaryKeyJoinColumn(name = "id")
public class Etudiant extends User {

    @Column(name = "tele", length = 20)
    private String tele;

    public Etudiant() {
        super();
    }

    public Etudiant(String nom, String email, String motDePasse, String tele) {
        super(nom, email, motDePasse);
        this.tele = tele;
    }

    public String getTele() {
        return tele;
    }

    public void setTele(String tele) {
        this.tele = tele;
    }
}
