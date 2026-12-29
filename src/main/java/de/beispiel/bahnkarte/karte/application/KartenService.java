package de.beispiel.bahnkarte.karte.application;

import de.beispiel.bahnkarte.karte.domain.Karte;
import de.beispiel.bahnkarte.karte.domain.KartenStatus;
import de.beispiel.bahnkarte.karte.domain.Kartennummer;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Anwendungsfälle rund um die Karte. Verdrahtet wird die Klasse in der Spring-Konfiguration. */
public class KartenService {

    private final KartenAblage ablage;
    private final Zahlungsanbieter zahlung;
    private final EreignisAusgang ereignisse;
    private final Clock uhr;

    /**
     * Verbindet den Anwendungsfall mit seinen Ports.
     *
     * @param ablage Speicher für Karten
     * @param zahlung Zahlungsdienst
     * @param ereignisse Ausgang für Fachereignisse
     * @param uhr Zeitquelle, in Tests verstellbar
     */
    public KartenService(KartenAblage ablage, Zahlungsanbieter zahlung, EreignisAusgang ereignisse, Clock uhr) {
        this.ablage = ablage;
        this.zahlung = zahlung;
        this.ereignisse = ereignisse;
        this.uhr = uhr;
    }

    /**
     * Bestellt und bezahlt eine Karte. Absichtlich keine umschließende Transaktion:
     * Während des Aufrufs beim Zahlungsdienst soll keine Datenbankverbindung blockiert sein,
     * und die Bestellung muss auch nach einem Timeout auffindbar bleiben (ADR-004).
     *
     * @param auftrag Angaben zur Bestellung
     * @return Karte im Status {@link KartenStatus#AKTIV} oder {@link KartenStatus#ZAHLUNG_ABGELEHNT}
     * @throws IdempotenzKonflikt wenn der Schlüssel schon für eine andere Bestellung benutzt wurde
     * @throws Zahlungsanbieter.NichtErreichbar wenn die Zahlung ungeklärt ist.
     *         Wiederholen mit demselben Schlüssel ist sicher.
     */
    public Karte bestellen(BestellAuftrag auftrag) {
        Karte karte = ablage.findeBestellung(auftrag.kundeId(), auftrag.idempotenzschluessel())
                .map(vorhanden -> pruefeGleicheBestellung(vorhanden, auftrag))
                .orElseGet(() -> ablage.speichern(Karte.bestellen(auftrag.kundeId(), auftrag.inhaber(),
                        auftrag.email(), auftrag.typ(), auftrag.gueltigAb(), LocalDate.now(uhr),
                        auftrag.idempotenzschluessel())));

        if (karte.status() != KartenStatus.BESTELLT) {
            return karte;
        }

        Zahlungsanbieter.Ergebnis ergebnis = zahlung.abbuchen(
                karte.nummer().wert(), karte.typ().jahrespreisCent(), auftrag.zahlungstoken());

        if (ergebnis == Zahlungsanbieter.Ergebnis.ABGELEHNT) {
            karte.zahlungAblehnen();
            return ablage.speichern(karte);
        }
        karte.aktivieren();
        Karte aktiv = ablage.speichern(karte);
        ereignisse.melden(new KarteAktiviert(aktiv.nummer().wert(), aktiv.email()));
        return aktiv;
    }

    /**
     * Fremde Karten gelten als "nicht gefunden", damit ihre Existenz nicht verraten wird.
     *
     * @param nummer gesuchte Karte
     * @param kundeId angemeldeter Kunde
     * @return die Karte des Kunden
     * @throws KarteNichtGefunden wenn es die Karte nicht gibt oder sie jemand anderem gehört
     */
    public Karte holenFuerKunde(Kartennummer nummer, String kundeId) {
        return ablage.finde(nummer)
                .filter(karte -> karte.kundeId().equals(kundeId))
                .orElseThrow(KarteNichtGefunden::new);
    }

    /**
     * Sperrt eine Karte. Eine bereits gesperrte Karte bleibt unverändert, die Wiederholung ist kein Fehler.
     *
     * @param nummer Karte, die gesperrt werden soll
     * @return die gesperrte Karte
     * @throws KarteNichtGefunden wenn es die Karte nicht gibt
     */
    public Karte sperren(Kartennummer nummer) {
        Karte karte = ablage.finde(nummer).orElseThrow(KarteNichtGefunden::new);
        if (karte.status() == KartenStatus.GESPERRT) {
            return karte;
        }
        karte.sperren(uhr.instant());
        return ablage.speichern(karte);
    }

    /**
     * Prüft den aktuellen Status für die Online-Kontrolle.
     *
     * @param nummer Kartennummer aus dem Kontrollcode
     * @return {@code true}, wenn die Karte existiert und aktiv ist
     */
    public boolean istAktiv(Kartennummer nummer) {
        return ablage.finde(nummer).filter(k -> k.status() == KartenStatus.AKTIV).isPresent();
    }

    /**
     * Liefert die Nummern gesperrter Karten für die Sperrliste.
     *
     * @param zeitpunkt frühester Zeitpunkt der Sperrung
     * @return Kartennummern, möglicherweise leer
     */
    public List<Kartennummer> gesperrtSeit(Instant zeitpunkt) {
        return ablage.gesperrtSeit(zeitpunkt);
    }

    /**
     * Vergleicht eine Wiederholung mit der ursprünglichen Bestellung.
     * Das Zahlungstoken zählt nicht dazu, denn nach einem Timeout darf ein anderes Zahlungsmittel benutzt werden.
     */
    private static Karte pruefeGleicheBestellung(Karte vorhanden, BestellAuftrag auftrag) {
        boolean gleich = vorhanden.typ() == auftrag.typ()
                && vorhanden.gueltigAb().equals(auftrag.gueltigAb())
                && vorhanden.inhaber().equals(auftrag.inhaber())
                && vorhanden.email().equals(auftrag.email());
        if (!gleich) {
            throw new IdempotenzKonflikt();
        }
        return vorhanden;
    }
}
