package KAW_11.UC1;
import java.time.LocalDate;
import java.util.Date;

public class Termin extends Main{
    private String titel;
    private String dateUnforma;
    private LocalDate date;
    private String notiz;

    public Termin(String titel, String dateUnforma, String notiz) {
        this.titel = titel;
        this.dateUnforma = dateUnforma;
        this.notiz = notiz;
    }

    public Termin(LocalDate date, String notiz, String titel) {
        this.date = date;
        this.notiz = notiz;
        this.titel = titel;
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

    public void setDateUnforma(String dateUnforma) {
        this.dateUnforma = dateUnforma;
    }
    //wird ein Date hinzugefügt wird bei einem Unformatierten Date dies Formatiert und anschließend in set Date gesteckt

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
