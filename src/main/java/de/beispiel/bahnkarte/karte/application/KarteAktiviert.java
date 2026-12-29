package de.beispiel.bahnkarte.karte.application;

/**
 * Fachereignis: Eine Karte wurde bezahlt und freigeschaltet.
 *
 * @param kartennummer Nummer der Karte
 * @param email Empfänger der Bestätigung. Personendatum, nicht loggen.
 */
public record KarteAktiviert(String kartennummer, String email) {
}
