package demo;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.bind.annotation.*;

@RestController
public class DemoAnalyseController {

    private final DemoAnalyseService analyseService;

    public DemoAnalyseController(DemoAnalyseService analyseService) {
        this.analyseService = analyseService;
    }

    @GetMapping("/demo/analyse/{terminId}")
    public String analyse(@PathVariable Integer terminId) {

        analyseService.analyse(terminId);

        System.out.println("Analyse abgeschlossen.");

        return "Analyse abgeschlossen. Ergebnisse in der Konsole.";
    }
}