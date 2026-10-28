package kalenderAnwendung.domaenen.user;

import jakarta.persistence.*;
import kalenderAnwendung.domaenen.kalender.KalenderEntity;
import kalenderAnwendung.domaenen.terminTeilnehmerEntity.TerminTeilnehmerEntity;

import java.util.List;

@Entity
@Table (name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String vorname;

    private String nachname;

    @OneToMany(mappedBy = "userEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<KalenderEntity> kalenderListe;

    @Column(name = "email", unique = true, nullable = false)
    private String e_mail;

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

    public String getE_mail() {
        return e_mail;
    }

    public void setE_mail(String e_mail) {
        this.e_mail = e_mail;
    }

    public List<TerminTeilnehmerEntity> getTerminTeilnehmerListe() {
        return terminTeilnehmerListe;
    }

    public void setTerminTeilnehmerListe(List<TerminTeilnehmerEntity> terminTeilnehmerListe) {
        this.terminTeilnehmerListe = terminTeilnehmerListe;
    }
}
