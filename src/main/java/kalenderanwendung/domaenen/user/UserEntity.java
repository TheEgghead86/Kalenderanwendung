package kalenderanwendung.domaenen.user;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerEntity;

import java.util.List;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String vorname;

    private String nachname;

    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<KalenderEntity> kalenderListe;

    @NotBlank(message = "Die E-Mail-Adresse darf nicht leer sein.")
    @Email(message = "Die E-Mail-Adresse hat ein ungültiges Format (z.B. beispiel@domain.com).")
    @Column(name = "email", unique = true, nullable = false)
    private String email;

    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TerminTeilnehmerEntity> terminTeilnehmerListe;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    public List<KalenderEntity> getKalenderListe() {
        return kalenderListe;
    }

    public void setKalenderListe(List<KalenderEntity> kalenderListe) {
        this.kalenderListe = kalenderListe;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<TerminTeilnehmerEntity> getTerminTeilnehmerListe() {
        return terminTeilnehmerListe;
    }

    public void setTerminTeilnehmerListe(List<TerminTeilnehmerEntity> terminTeilnehmerListe) {
        this.terminTeilnehmerListe = terminTeilnehmerListe;
    }
}
