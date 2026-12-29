package de.beispiel.bahnkarte.karte.application;

/** Ausgehender Port: externer Zahlungsdienst. */
public interface Zahlungsanbieter {

    /** Eindeutiger Ausgang einer Abbuchung. */
    enum Ergebnis {
        /** Der Betrag wurde abgebucht. */
        ANGENOMMEN,
        /** Es wurde nichts abgebucht. */
        ABGELEHNT
    }

    /**
     * Bucht einen Betrag ab.
     *
     * <p>Muss idempotent sein: Dieselbe Referenz darf höchstens einmal abgebucht werden.
     *
     * @param referenz eindeutige Kennung der Zahlung, hier die Kartennummer
     * @param betragCent Betrag in Cent
     * @param zahlungstoken Token des Zahlungsmittels
     * @return angenommen oder abgelehnt
     * @throws NichtErreichbar wenn der Ausgang unbekannt ist, etwa bei einem Timeout
     */
    Ergebnis abbuchen(String referenz, long betragCent, String zahlungstoken);

    /** Der Ausgang der Zahlung ist unbekannt. Die Bestellung darf wiederholt werden. */
    class NichtErreichbar extends RuntimeException {
        /**
         * Erzeugt die Ausnahme.
         *
         * @param meldung technische Beschreibung für das Log
         */
        public NichtErreichbar(String meldung) {
            super(meldung);
        }
    }
}
