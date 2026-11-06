package kalenderanwendung.domaenen.termin;

import jakarta.persistence.*;
import kalenderanwendung.domaenen.kalender.KalenderEntity;
import kalenderanwendung.domaenen.terminteilnehmerentity.TerminTeilnehmerEntity;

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

    @Column(name = "ist_ganztaegig",columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean istGanztaegig = false;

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

    public Boolean getIstGanztaegig() {
        return istGanztaegig;
    }

    public void setIstGanztaegig(Boolean istGanztaegig) {
        this.istGanztaegig = istGanztaegig;
    }

    @OneToMany(mappedBy = "terminEntity", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TerminTeilnehmerEntity> teilnehmerListe;

    public List<TerminTeilnehmerEntity> getTeilnehmerListe() {
        return teilnehmerListe;
    }

    public void setTeilnehmerListe(List<TerminTeilnehmerEntity> teilnehmerListe) {
        this.teilnehmerListe = teilnehmerListe;
    }

}
