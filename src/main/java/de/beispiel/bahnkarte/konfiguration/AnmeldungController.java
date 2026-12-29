package de.beispiel.bahnkarte.konfiguration;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sagt einer Oberfläche, wer angemeldet ist, damit sie nur passende Funktionen zeigt. */
@RestController
class AnmeldungController {

    private static final String ROLLEN_PRAEFIX = "ROLE_";

    /**
     * Angemeldeter Benutzer.
     *
     * @param name Anmeldename
     * @param rollen Rollen ohne technisches Präfix, etwa {@code KUNDE}
     */
    record Angemeldet(String name, List<String> rollen) {
    }

    /**
     * Liefert den angemeldeten Benutzer. Bei falschem Passwort antwortet schon Spring Security mit 401.
     *
     * @param anmeldung geprüfte Anmeldung
     * @return Name und Rollen
     */
    @GetMapping("/api/ich")
    Angemeldet ich(Authentication anmeldung) {
        // Spring Security vermerkt hier auch die Art der Anmeldung, deshalb nur echte Rollen übernehmen
        List<String> rollen = anmeldung.getAuthorities().stream()
                .map(recht -> recht.getAuthority())
                .filter(recht -> recht != null && recht.startsWith(ROLLEN_PRAEFIX))
                .map(recht -> recht.substring(ROLLEN_PRAEFIX.length()))
                .toList();
        return new Angemeldet(anmeldung.getName(), rollen);
    }
}
