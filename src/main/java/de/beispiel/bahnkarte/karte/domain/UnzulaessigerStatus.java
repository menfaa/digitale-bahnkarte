package de.beispiel.bahnkarte.karte.domain;

/** Eine Aktion passt nicht zum aktuellen Status der Karte. Wird als HTTP 409 beantwortet. */
public class UnzulaessigerStatus extends IllegalStateException {
    /**
     * Erzeugt die Ausnahme.
     *
     * @param meldung Text, der dem Aufrufer angezeigt wird. Darf keine internen Details enthalten.
     */
    public UnzulaessigerStatus(String meldung) {
        super(meldung);
    }
}
