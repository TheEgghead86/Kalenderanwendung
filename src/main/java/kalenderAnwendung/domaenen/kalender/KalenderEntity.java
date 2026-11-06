package kalenderAnwendung.domaenen.kalender;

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

import kalenderAnwendung.domaenen.termin.TerminEntity;
import kalenderAnwendung.domaenen.user.UserEntity;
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
    @JoinColumn(name = "user_id")
    private UserEntity userEntity;

    @OneToMany(mappedBy = "kalenderEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TerminEntity> terminListe;

    @CreationTimestamp
    private Timestamp erstellt_am;

    @Column( name = "ist_gelöscht", columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean ist_geloescht = false;

    public KalenderEntity() {}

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

    public Timestamp getErstellt_am() {
        return erstellt_am;
    }

    public void setErstellt_am(Timestamp erstellt) {
        this.erstellt_am = erstellt;
    }

    public Boolean getIst_geloescht() {
        return ist_geloescht;
    }

    public void setIst_geloescht(Boolean ist_geloescht) {
        this.ist_geloescht = ist_geloescht;
    }
}
