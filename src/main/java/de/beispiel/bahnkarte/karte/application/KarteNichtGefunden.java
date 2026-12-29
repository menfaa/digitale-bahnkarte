package de.beispiel.bahnkarte.karte.application;

/** Die Karte existiert nicht oder gehört jemand anderem. Beides sieht für den Aufrufer gleich aus (HTTP 404). */
public class KarteNichtGefunden extends RuntimeException {
    /** Erzeugt die Ausnahme mit einer festen Meldung, die nichts über fremde Karten verrät. */
    public KarteNichtGefunden() {
        super("Karte nicht gefunden");
    }
}
