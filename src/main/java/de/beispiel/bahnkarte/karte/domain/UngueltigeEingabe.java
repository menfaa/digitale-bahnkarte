package de.beispiel.bahnkarte.karte.domain;

/** Eine Eingabe verletzt eine Fachregel. Wird als HTTP 400 beantwortet. */
public class UngueltigeEingabe extends IllegalArgumentException {
    /**
     * Erzeugt die Ausnahme.
     *
     * @param meldung Text, der dem Aufrufer angezeigt wird. Darf keine internen Details enthalten.
     */
    public UngueltigeEingabe(String meldung) {
        super(meldung);
    }
}
