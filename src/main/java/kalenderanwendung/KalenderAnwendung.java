package kalenderanwendung;

import kalenderanwendung.controller.CliController;
import kalenderanwendung.controller.DataBaseControl;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//Docker war bei dir nicht anständig installiert
//habs für dich gefixed :)
@SpringBootApplication
public class KalenderAnwendung implements CommandLineRunner {

    private final CliController cliController;

    public KalenderAnwendung(CliController cliController) {
        this.cliController = cliController;
    }

    public static void main(String[] args) {
        DataBaseControl.startDatabaseAutomatically();
        SpringApplication.run(KalenderAnwendung.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        cliController.start();
    }
}