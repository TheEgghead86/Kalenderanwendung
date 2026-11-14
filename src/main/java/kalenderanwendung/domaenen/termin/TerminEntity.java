package kalenderanwendung.domaenen.termin;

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

    private String titel;

    @Column(columnDefinition = "TEXT")
    private String beschreibung;

    private Timestamp anfang;

    private Timestamp ende;

    @Column(name = "ist_ganztaegig",columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean istGanztaegig = false;

    @Column(name = "ist_geloescht",columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean istGeloescht = false;

    private Timestamp istGeloeschtAm;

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

    public String getTitel() {
        return titel;
    }

    public void setTitel(String titel) {
        this.titel = titel;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public Timestamp  getIstGeloeschtAm() {
        return istGeloeschtAm;
    }

    public void setIstGeloeschtAm(Timestamp istGeloeschtAm) {
        this.istGeloeschtAm = istGeloeschtAm;
    }

    public Boolean isIstGeloescht() {
        return istGeloescht;
    }
}
