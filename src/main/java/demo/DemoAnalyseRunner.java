package demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoAnalyseRunner implements CommandLineRunner {

    private final DemoAnalyseService analyseService;

    public DemoAnalyseRunner(DemoAnalyseService analyseService) {
        this.analyseService = analyseService;
    }

    @Override
    public void run(String... args) {

        System.out.println("===== DEMO ANALYSE START =====");

        analyseService.analyse(100);

        System.out.println("===== DEMO ANALYSE ENDE =====");
    }
}