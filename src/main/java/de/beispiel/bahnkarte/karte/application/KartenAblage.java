package de.beispiel.bahnkarte.karte.application;

import de.beispiel.bahnkarte.karte.domain.Karte;
import de.beispiel.bahnkarte.karte.domain.Kartennummer;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Ausgehender Port: Speicherung von Karten.
 *
 * <p>Der Kern kennt nur diese Schnittstelle. In der Anwendung steckt PostgreSQL oder H2 dahinter,
 * in den Tests eine einfache Map.
 */
public interface KartenAblage {

    /**
     * Speichert sofort dauerhaft und liefert die Karte mit neuer Version zurück.
     *
     * @param karte neue oder geänderte Karte
     * @return die gespeicherte Karte mit neuer Version
     */
    Karte speichern(Karte karte);

    /**
     * Sucht eine Karte.
     *
     * @param nummer gesuchte Kartennummer
     * @return die Karte oder leer
     */
    Optional<Karte> finde(Kartennummer nummer);

    /**
     * Sucht eine frühere Bestellung mit demselben Schlüssel.
     *
     * @param kundeId Kunde, dem die Bestellung gehört
     * @param idempotenzschluessel Schlüssel der Bestellung
     * @return die vorhandene Karte oder leer
     */
    Optional<Karte> findeBestellung(String kundeId, String idempotenzschluessel);

    /**
     * Liefert die Nummern gesperrter Karten.
     *
     * @param zeitpunkt frühester Zeitpunkt der Sperrung, einschließlich
     * @return Kartennummern ohne feste Reihenfolge
     */
    List<Kartennummer> gesperrtSeit(Instant zeitpunkt);
}
