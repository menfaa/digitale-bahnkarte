package de.beispiel.bahnkarte.karte.application;

/** Derselbe Schlüssel wurde für zwei verschiedene Bestellungen benutzt. Wird als HTTP 409 beantwortet. */
public class IdempotenzKonflikt extends RuntimeException {
    /** Erzeugt die Ausnahme mit einer festen Meldung. */
    public IdempotenzKonflikt() {
        super("Idempotency-Key wurde bereits für eine andere Bestellung verwendet");
    }
}
