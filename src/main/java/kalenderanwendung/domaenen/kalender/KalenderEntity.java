package kalenderanwendung.domaenen.kalender;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.user.UserEntity;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "kalender")
public class KalenderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity userEntity;

    @OneToMany(mappedBy = "kalenderEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TerminEntity> terminListe;

    @CreationTimestamp
    @Column( name = "erstellt_am")
    private Timestamp erstelltAm;

    @Column( name = "ist_gelöscht", columnDefinition = "BOOLEAN DEFAULT false")
    private boolean istGeloescht = false;


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public UserEntity getUserEntity() {
        return userEntity;
    }

    public void setUserEntity(UserEntity userEntity) {
        this.userEntity = userEntity;
    }

    public List<TerminEntity> getTerminListe() {
        return terminListe;
    }

    public void setTerminListe(List<TerminEntity> terminListe) {
        this.terminListe = terminListe;
    }

    public Timestamp getErstelltAm() {
        return erstelltAm;
    }

    public void setErstelltAm(Timestamp erstelltAm) {
        this.erstelltAm = erstelltAm;
    }

    public Boolean getIstgeloescht() {
        return istGeloescht;
    }

    public void setIstgeloescht(Boolean istGeloescht) {
        this.istGeloescht = istGeloescht;
    }
}
