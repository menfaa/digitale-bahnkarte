package de.beispiel.bahnkarte.karte.domain;

/** Angebotene Kartentypen. Preise und Rabatte sind frei erfunden. */
public enum KartenTyp {
    /** 25 % Rabatt für 59,90 € im Jahr. */
    BASIS_25(25, 5_990),
    /** 50 % Rabatt für 229,00 € im Jahr. */
    KOMFORT_50(50, 22_900);

    private final int rabattProzent;
    private final long jahrespreisCent;

    KartenTyp(int rabattProzent, long jahrespreisCent) {
        this.rabattProzent = rabattProzent;
        this.jahrespreisCent = jahrespreisCent;
    }

    /** {@return Rabatt auf den Fahrpreis in Prozent} */
    public int rabattProzent() {
        return rabattProzent;
    }

    /** {@return Preis für ein Jahr in Cent, damit keine Rundungsfehler entstehen} */
    public long jahrespreisCent() {
        return jahrespreisCent;
    }
}
