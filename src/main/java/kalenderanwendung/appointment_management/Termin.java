package kalenderanwendung.appointment_management;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Termin{
    private Integer id;
    private String titel;
    // Wird über die bestehende Konstruktor-/Setter-Schnittstelle geschrieben, derzeit nicht gelesen.
    @SuppressWarnings("PMD.UnusedPrivateField")
    private String dateUnformat;

    private LocalDate date;
    private String notiz;
    private String terminOwner;
    private Integer terminOwnerId;
    private LocalDateTime begin;
    private LocalDateTime end;
    private boolean ganztaegig = false;
    private List<?> teilnehmer = List.of();

    public Termin(String titel, String dateUnformat, String notiz) {
        this.titel = titel;
        this.dateUnformat = dateUnformat;
        this.notiz = notiz;
    }


    public Termin(LocalDate date, String notiz, String titel) {
        this.date = date;
        this.notiz = notiz;
        this.titel = titel;
    }

    public <E> Termin(String terminOwner, String titel,
                      LocalDateTime begin, LocalDateTime end,
                      String beschreibung, List<E> es) {
        this.terminOwner = terminOwner;
        this.titel = titel;
        this.begin = begin;
        this.end = end;
        this.date = begin == null ? null : begin.toLocalDate();
        this.notiz = beschreibung;
        this.teilnehmer = List.copyOf(es);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTerminOwner() {
        return terminOwner;
    }

    public Integer getTerminOwnerId() {
        return terminOwnerId;
    }

    public void setTerminOwnerId(Integer terminOwnerId) {
        this.terminOwnerId = terminOwnerId;
    }

    public LocalDateTime getBegin() {
        return begin;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public List<?> getTeilnehmer() {
        return teilnehmer;
    }

    public String getNotiz() {
        return notiz;
    }

    public void setNotiz(String notiz) {
        this.notiz = notiz;
    }

    public void setBegin(LocalDateTime begin) {
        this.begin = begin;
        this.date = begin == null ? null : begin.toLocalDate();
    }

    public void setEnd(LocalDateTime end) {
        this.end = end;
    }

    public boolean isGanztaegig() {
        return ganztaegig;
    }

    public void setGanztaegig(boolean ganztaegig) {
        this.ganztaegig = ganztaegig;
    }

    public <E> void setTeilnehmer(List<E> teilnehmer) {
        this.teilnehmer = List.copyOf(teilnehmer);
    }

    public String getTitel() {
        return titel;
    }

    public void setTitel(String titel) {
        this.titel = titel;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDateUnforma(String dateUnformat) {
        this.dateUnformat = dateUnformat;
    }
    //wird ein Date hinzugefügt wird bei einem Unformatierten Date dies Formatiert und anschließend in set Date gesteckt

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
