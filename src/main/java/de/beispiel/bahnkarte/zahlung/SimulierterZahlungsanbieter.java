package de.beispiel.bahnkarte.zahlung;

import de.beispiel.bahnkarte.karte.application.Zahlungsanbieter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Ersatz für einen echten Zahlungsdienst, nicht im Profil {@code prod}.
 *
 * <p>Verhalten je Token: {@code tok_abgelehnt} lehnt ab, {@code tok_timeout} ist nicht erreichbar,
 * alles andere wird angenommen.
 */
@Component
@Profile("!prod")
public class SimulierterZahlungsanbieter implements Zahlungsanbieter {

    /** Merkt sich Ergebnisse je Referenz und macht das Abbuchen dadurch idempotent. */
    private final Map<String, Ergebnis> buchungen = new ConcurrentHashMap<>();

    @Override
    public Ergebnis abbuchen(String referenz, long betragCent, String zahlungstoken) {
        if ("tok_timeout".equals(zahlungstoken)) {
            throw new NichtErreichbar("Zahlungsdienst antwortet nicht");
        }
        return buchungen.computeIfAbsent(referenz, r ->
                "tok_abgelehnt".equals(zahlungstoken) ? Ergebnis.ABGELEHNT : Ergebnis.ANGENOMMEN);
    }
}
