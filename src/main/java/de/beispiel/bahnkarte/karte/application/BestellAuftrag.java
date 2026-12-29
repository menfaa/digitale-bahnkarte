package de.beispiel.bahnkarte.karte.application;

import de.beispiel.bahnkarte.karte.domain.KartenTyp;
import java.time.LocalDate;

/**
 * Alle Angaben zu einer Bestellung.
 *
 * @param kundeId Anmeldename des Kunden, dem die Karte gehört
 * @param inhaber Name, der bei der Kontrolle mit dem Ausweis verglichen wird
 * @param email Adresse für die Bestätigung
 * @param typ Kartentyp mit Preis und Rabatt
 * @param gueltigAb erster Gültigkeitstag
 * @param zahlungstoken Token des Zahlungsdienstes. Kartendaten erreichen dieses System nie.
 * @param idempotenzschluessel Schlüssel der Bestellung, erkennt Wiederholungen
 */
public record BestellAuftrag(String kundeId, String inhaber, String email, KartenTyp typ,
                             LocalDate gueltigAb, String zahlungstoken, String idempotenzschluessel) {
}
