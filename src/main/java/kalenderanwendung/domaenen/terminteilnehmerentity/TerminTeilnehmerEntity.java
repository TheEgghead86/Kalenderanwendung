package kalenderanwendung.domaenen.terminteilnehmerentity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import kalenderanwendung.domaenen.termin.TerminEntity;
import kalenderanwendung.domaenen.user.UserEntity;

@Entity
@Table(name = "termin_teilnehmer")
public class TerminTeilnehmerEntity {

    @EmbeddedId
    private TerminTeilnehmerId id = new TerminTeilnehmerId();

    @ManyToOne
    @MapsId("terminId")
    @JoinColumn(name = "termin_id", nullable = false)
    private TerminEntity terminEntity;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity userEntity;

    @Column(name = "teilgenommen", columnDefinition = "BOOLEAN DEFAULT false")
    private boolean teilgenommen = false;

    public TerminTeilnehmerId getId() {
        return id;
    }

    public void setId(TerminTeilnehmerId id) {
        this.id = id;
    }

    public TerminEntity getTerminEntity() {
        return terminEntity;
    }

    public void setTerminEntity(TerminEntity terminEntity) {
        this.terminEntity = terminEntity;
    }

    public UserEntity getUserEntity() {
        return userEntity;
    }

    public void setUserEntity(UserEntity userEntity) {
        this.userEntity = userEntity;
    }

    public boolean getTeilgenommen() {
        return teilgenommen;
    }

    public void setTeilgenommen(Boolean teilgenommen) {
        this.teilgenommen = teilgenommen;
    }
}
