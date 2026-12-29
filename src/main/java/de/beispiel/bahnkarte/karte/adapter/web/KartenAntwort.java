package de.beispiel.bahnkarte.karte.adapter.web;

import de.beispiel.bahnkarte.karte.domain.Karte;
import java.time.LocalDate;

/**
 * JSON-Antwort mit den Kartendaten. E-Mail und Kundenkennung fehlen absichtlich.
 *
 * @param kartennummer Nummer der Karte
 * @param inhaber Name auf der Karte
 * @param typ Kartentyp
 * @param rabattProzent Rabatt in Prozent
 * @param gueltigAb erster Gültigkeitstag
 * @param gueltigBis letzter Gültigkeitstag
 * @param status aktueller Status
 */
record KartenAntwort(String kartennummer, String inhaber, String typ, int rabattProzent,
                     LocalDate gueltigAb, LocalDate gueltigBis, String status) {

    /**
     * Wandelt eine Karte in die Antwort um.
     *
     * @param k Karte aus dem Kern
     * @return Daten für den Client
     */
    static KartenAntwort von(Karte k) {
        return new KartenAntwort(k.nummer().wert(), k.inhaber(), k.typ().name(), k.typ().rabattProzent(),
                k.gueltigAb(), k.gueltigBis(), k.status().name());
    }
}
