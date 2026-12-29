package de.beispiel.bahnkarte.konfiguration;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Benutzer aus {@code demo-benutzer.yml} oder, falls sie fehlt, aus {@code demo-benutzer.beispiel.yml}.
 *
 * @param benutzer alle eingetragenen Benutzer
 */
@ConfigurationProperties("bahnkarte.demo")
record DemoBenutzer(List<Eintrag> benutzer) {

    /** Rollen, die die Sicherheitsregeln kennen. */
    enum Rolle {
        /** Reisende mit eigenen Karten. */
        KUNDE,
        /** Kundenservice, darf Karten sperren. */
        SERVICE,
        /** Kontrolliert Karten im Zug. */
        ZUGPERSONAL
    }

    /**
     * Ein Benutzer.
     *
     * @param name Anmeldename
     * @param passwort Klartext oder verschlüsselt mit vorangestelltem Verfahren, etwa <code>{bcrypt}</code>
     * @param rolle bestimmt, was der Benutzer darf
     */
    record Eintrag(String name, String passwort, Rolle rolle) {

        /** {@return das Passwort in der Form, die Spring Security erwartet} */
        String passwortFuerSpring() {
            return passwort.startsWith("{") ? passwort : "{noop}" + passwort;
        }
    }
}
