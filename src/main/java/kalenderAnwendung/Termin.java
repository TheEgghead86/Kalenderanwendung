package kalenderAnwendung;

import java.time.LocalDateTime;
import java.util.List;

public class Termin {
    String terminOwner;
    String titel; //(*)
    LocalDateTime begin; //(*)
    LocalDateTime end; //(*)
    String description;
    List<String> teilnehmer;

    /*-----------------------------------------------
    * Constructor
    * -----------------------------------------------*/
    public Termin() {
    }

    /*-----------------------------------------------
    * Getter und Setter
    * -----------------------------------------------*/
    public String getTerminOwner() {
        return terminOwner;
    }

    public void setTerminOwner(String terminOwner) {
        this.terminOwner = terminOwner;
    }

    public String getTitel() {
        return titel;
    }

    public void setTitel(String titel) {
        this.titel = titel;
    }

    public LocalDateTime getBegin() {
        return begin;
    }

    public void setBegin(LocalDateTime begin) {
        this.begin = begin;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public void setEnd(LocalDateTime end) {
        this.end = end;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTeilnehmer() {
        return teilnehmer;
    }

    public void setTeilnehmer(List<String> teilnehmer) {
        this.teilnehmer = teilnehmer;
    }
}
