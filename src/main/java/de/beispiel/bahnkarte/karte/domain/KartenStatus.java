package de.beispiel.bahnkarte.karte.domain;

/**
 * Lebenszyklus einer Karte.
 *
 * <p>Erlaubte Wechsel: {@link #BESTELLT} nach {@link #AKTIV} oder {@link #ZAHLUNG_ABGELEHNT},
 * danach {@link #AKTIV} nach {@link #GESPERRT}. Alle anderen verhindert {@link Karte}.
 */
public enum KartenStatus {
    /** Bestellung gespeichert, Zahlung noch offen. */
    BESTELLT,
    /** Bezahlt. Nur in diesem Status gibt es Kontrollcodes. */
    AKTIV,
    /** Der Zahlungsdienst hat abgelehnt. Endzustand. */
    ZAHLUNG_ABGELEHNT,
    /** Vom Kundenservice gesperrt. Endzustand. */
    GESPERRT
}
