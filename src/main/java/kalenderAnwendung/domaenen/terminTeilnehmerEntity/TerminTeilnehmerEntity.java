package kalenderAnwendung.domaenen.terminTeilnehmerEntity;

import jakarta.persistence.*;
import kalenderAnwendung.domaenen.termin.TerminEntity;
import kalenderAnwendung.domaenen.user.UserEntity;

@Entity
@Table(name = "termin_teilnehmer") // Entspricht der Tabelle im ER-Diagramm[cite: 4]
public class TerminTeilnehmerEntity {

    @EmbeddedId
    private TerminTeilnehmerId id = new TerminTeilnehmerId();

    @ManyToOne
    @MapsId("terminId")
    @JoinColumn(name = "termin_id")
    private TerminEntity terminEntity;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "user_id")
    private UserEntity userEntity;

    @Column(name = "teilgenommen", columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean teilgenommen = false; // Entspricht "teilgenommen?" im Diagramm[cite: 4]

    public TerminTeilnehmerEntity() {}

    // --- Getter und Setter ---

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

    public Boolean getTeilgenommen() {
        return teilgenommen;
    }

    public void setTeilgenommen(Boolean teilgenommen) {
        this.teilgenommen = teilgenommen;
    }
}
