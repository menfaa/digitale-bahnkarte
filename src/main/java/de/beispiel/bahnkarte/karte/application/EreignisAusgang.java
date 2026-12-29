package de.beispiel.bahnkarte.karte.application;

/** Ausgehender Port: Fachereignisse an andere Module melden. */
public interface EreignisAusgang {
    /**
     * Meldet ein Ereignis. Der Aufrufer weiß nicht, wer es empfängt.
     *
     * @param ereignis Fachereignis, zum Beispiel {@link KarteAktiviert}
     */
    void melden(Object ereignis);
}
