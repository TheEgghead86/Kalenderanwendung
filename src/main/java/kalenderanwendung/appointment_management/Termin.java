package kalenderanwendung.appointment_management;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Termin{
    private String titel;

    @SuppressWarnings("PMD.UnusedPrivateField")
    private String dateUnformat;

    private LocalDate date;
    private String notiz;
    private String terminOwner;
    private LocalDateTime begin;
    private LocalDateTime end;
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

    public String getTerminOwner() {
        return terminOwner;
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
