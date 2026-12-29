package de.beispiel.bahnkarte.benachrichtigung;

import de.beispiel.bahnkarte.karte.application.KarteAktiviert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Verschickt Bestätigungen, sobald eine Karte aktiv ist.
 *
 * <p>Läuft asynchron: Ein Ausfall des Mailservers darf keine Bestellung scheitern lassen.
 * Geht die Anwendung vor dem Versand aus, ist die Nachricht verloren (Risiko R2).
 */
@Component
class BestaetigungsVersand {

    private static final Logger LOG = LoggerFactory.getLogger(BestaetigungsVersand.class);

    /**
     * Reagiert auf eine aktivierte Karte.
     *
     * @param ereignis Kartennummer und Empfänger
     */
    @Async
    @EventListener
    public void beiAktivierung(KarteAktiviert ereignis) {
        // Hier käme der Mailversand an ereignis.email(). Die Adresse wird bewusst nicht geloggt.
        LOG.info("Bestätigung für Karte {} versendet (simuliert)", ereignis.kartennummer());
    }
}
