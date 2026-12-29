package de.beispiel.bahnkarte.karte.adapter.web;

import de.beispiel.bahnkarte.karte.application.BestellAuftrag;
import de.beispiel.bahnkarte.karte.application.KartenService;
import de.beispiel.bahnkarte.karte.domain.Karte;
import de.beispiel.bahnkarte.karte.domain.KartenStatus;
import de.beispiel.bahnkarte.karte.domain.Kartennummer;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST-Schnittstelle für Karten. Übersetzt nur zwischen HTTP und {@link KartenService}. */
@RestController
@RequestMapping("/api/karten")
class KartenController {

    private final KartenService karten;

    /**
     * Erzeugt den Controller.
     *
     * @param karten Anwendungsfälle rund um die Karte
     */
    KartenController(KartenService karten) {
        this.karten = karten;
    }

    /**
     * Bestellt und bezahlt eine Karte.
     *
     * @param anfrage Angaben zur Karte
     * @param idempotenzschluessel vom Client erzeugte UUID, bei Wiederholung dieselbe
     * @param kunde angemeldeter Kunde
     * @return 201 mit aktiver Karte oder 402 bei abgelehnter Zahlung
     */
    @PostMapping
    ResponseEntity<KartenAntwort> bestellen(@Valid @RequestBody BestellAnfrage anfrage,
                                            @RequestHeader("Idempotency-Key") UUID idempotenzschluessel,
                                            Principal kunde) {
        Karte karte = karten.bestellen(new BestellAuftrag(kunde.getName(), anfrage.inhaber(), anfrage.email(),
                anfrage.typ(), anfrage.gueltigAb(), anfrage.zahlungstoken(), idempotenzschluessel.toString()));
        HttpStatus status = karte.status() == KartenStatus.ZAHLUNG_ABGELEHNT
                ? HttpStatus.PAYMENT_REQUIRED : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(KartenAntwort.von(karte));
    }

    /**
     * Zeigt eine eigene Karte.
     *
     * @param nummer Kartennummer
     * @param kunde angemeldeter Kunde
     * @return Kartendaten
     */
    @GetMapping("/{nummer}")
    KartenAntwort anzeigen(@PathVariable("nummer") String nummer, Principal kunde) {
        return KartenAntwort.von(karten.holenFuerKunde(new Kartennummer(nummer), kunde.getName()));
    }

    /**
     * Sperrt eine Karte. Nur für den Kundenservice, die Rolle prüft die Sicherheitskonfiguration.
     *
     * @param nummer Kartennummer
     * @return die gesperrte Karte
     */
    @PostMapping("/{nummer}/sperrung")
    KartenAntwort sperren(@PathVariable("nummer") String nummer) {
        return KartenAntwort.von(karten.sperren(new Kartennummer(nummer)));
    }
}
