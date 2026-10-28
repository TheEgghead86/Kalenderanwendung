package kalenderAnwendung.domaenen.termin;

import jakarta.persistence.*;
import kalenderAnwendung.domaenen.kalender.KalenderEntity;
import kalenderAnwendung.domaenen.terminTeilnehmerEntity.TerminTeilnehmerEntity;

import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name = "termin")
public class TerminEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "kalender_id")
    private KalenderEntity kalenderEntity;

    private Timestamp anfang;

    private Timestamp ende;

    @Column(columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean ist_ganztaegig = false;

    public TerminEntity() {}

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public KalenderEntity getKalenderEntity() {
        return kalenderEntity;
    }

    public void setKalenderEntity(KalenderEntity kalenderEntity) {
        this.kalenderEntity = kalenderEntity;
    }

    public Timestamp getAnfang() {
        return anfang;
    }

    public void setAnfang(Timestamp anfang) {
        this.anfang = anfang;
    }

    public Timestamp getEnde() {
        return ende;
    }

    public void setEnde(Timestamp ende) {
        this.ende = ende;
    }

    public Boolean getIst_ganztaegig() {
        return ist_ganztaegig;
    }

    public void setIst_ganztaegig(Boolean ist_ganztaegig) {
        this.ist_ganztaegig = ist_ganztaegig;
    }
    // Ein Termin hat eine Liste von Teilnehmereinträgen (Zwischentabelle)
    @OneToMany(mappedBy = "terminEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TerminTeilnehmerEntity> teilnehmerListe;

// --- Getter und Setter ---

    public List<TerminTeilnehmerEntity> getTeilnehmerListe() {
        return teilnehmerListe;
    }

    public void setTeilnehmerListe(List<TerminTeilnehmerEntity> teilnehmerListe) {
        this.teilnehmerListe = teilnehmerListe;
    }

}
