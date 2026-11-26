package kalenderanwendung.domaenen.termin;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class CsvExportService {

    private static final DateTimeFormatter DATUM_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final TerminRepository terminRepository;

    public CsvExportService(TerminRepository terminRepository) {
        this.terminRepository = terminRepository;
    }

    public void exportiereKalenderAlsCsv(Integer kalenderId, Path zielDatei)
            throws IOException {

        List<TerminEntity> termine =
                terminRepository.findByKalenderEntityId(kalenderId);

        StringBuilder csv = new StringBuilder();

        //Für Umlaute
        csv.append('\uFEFF');

        csv.append("ID;Titel;Beschreibung;Anfang;Ende;Ganztägig\n");

        for (TerminEntity termin : termine) {
            csv.append(termin.getId()).append(';')
                    .append(csvFeld(termin.getTitel())).append(';')
                    .append(csvFeld(termin.getBeschreibung())).append(';')
                    .append(csvFeld(formatiereDatum(termin.getAnfang()))).append(';')
                    .append(csvFeld(formatiereDatum(termin.getEnde()))).append(';')
                    .append(termin.getIstGanztaegig())
                    .append('\n');
        }

        Files.writeString(zielDatei, csv, StandardCharsets.UTF_8);
    }

    private String formatiereDatum(Timestamp timestamp) {
        if (timestamp == null) {
            return "";
        }

        return timestamp.toLocalDateTime().format(DATUM_FORMAT);
    }

    private String csvFeld(String wert) {
        if (wert == null) {
            return "";
        }

        // Anführungszeichen innerhalb eines Feldes verdoppeln.
        String escaped = wert.replace("\"", "\"\"");

        // Felder mit Sonderzeichen in Anführungszeichen setzen.
        if (escaped.contains(";") || escaped.contains("\"")
                || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }

        return escaped;
    }

}