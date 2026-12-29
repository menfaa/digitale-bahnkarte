package de.beispiel.bahnkarte.konfiguration;

import de.beispiel.bahnkarte.karte.application.EreignisAusgang;
import de.beispiel.bahnkarte.karte.application.KartenAblage;
import de.beispiel.bahnkarte.karte.application.KartenService;
import de.beispiel.bahnkarte.karte.application.Zahlungsanbieter;
import de.beispiel.bahnkarte.kontrolle.application.KontrollService;
import de.beispiel.bahnkarte.kontrolle.domain.KontrollcodePruefer;
import de.beispiel.bahnkarte.kontrolle.domain.KontrollcodeSignierer;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Einzige Stelle, an der der frameworkfreie Kern mit Spring verbunden wird. */
@Configuration
class AnwendungsKonfiguration {

    /** {@return Uhr in deutscher Zeit, weil Gültigkeitstage dort um Mitternacht wechseln} */
    @Bean
    Clock uhr() {
        return Clock.system(ZoneId.of("Europe/Berlin"));
    }

    /**
     * Leitet Fachereignisse an Spring weiter.
     *
     * @param publisher Ereignisverteiler von Spring
     * @return Ausgang für den Kern
     */
    @Bean
    EreignisAusgang ereignisAusgang(ApplicationEventPublisher publisher) {
        return publisher::publishEvent;
    }

    /**
     * Erzeugt die Anwendungsfälle der Karte.
     *
     * @param ablage Speicher
     * @param zahlung Zahlungsdienst
     * @param ereignisse Ausgang für Ereignisse
     * @param uhr Zeitquelle
     * @return verdrahteter Service
     */
    @Bean
    KartenService kartenService(KartenAblage ablage, Zahlungsanbieter zahlung,
                                EreignisAusgang ereignisse, Clock uhr) {
        return new KartenService(ablage, zahlung, ereignisse, uhr);
    }

    /**
     * Erzeugt die Anwendungsfälle der Kontrolle.
     *
     * @param karten Zugriff auf Karten
     * @param signierer signiert Codes
     * @param pruefer prüft Codes
     * @param uhr Zeitquelle
     * @return verdrahteter Service
     */
    @Bean
    KontrollService kontrollService(KartenService karten, KontrollcodeSignierer signierer,
                                    KontrollcodePruefer pruefer, Clock uhr) {
        return new KontrollService(karten, signierer, pruefer, uhr);
    }
}
