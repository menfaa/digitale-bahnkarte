package de.beispiel.bahnkarte;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/** Einstiegspunkt der Anwendung. Startet Spring Boot und schaltet asynchrone Ereignisse ein. */
@EnableAsync
@SpringBootApplication
public class BahnkarteApplication {

    /**
     * Startet die Anwendung.
     *
     * @param args Startparameter, werden an Spring Boot weitergereicht
     */
    public static void main(String[] args) {
        SpringApplication.run(BahnkarteApplication.class, args);
    }
}
