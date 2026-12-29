package de.beispiel.bahnkarte.kontrolle.domain;

import java.time.LocalDate;

/**
 * Ergebnis einer Kontrolle.
 *
 * @param urteil Entscheidung
 * @param inhaber Name für den Ausweisvergleich, {@code null} bei ungültigem Code
 * @param typ Kartentyp, {@code null} bei ungültigem Code
 * @param gueltigBis letzter Gültigkeitstag, {@code null} bei ungültigem Code
 */
public record Kontrollergebnis(Urteil urteil, String inhaber, String typ, LocalDate gueltigBis) {

    /** Mögliche Entscheidungen einer Kontrolle. */
    public enum Urteil {
        /** Karte und Code sind in Ordnung. */
        GUELTIG,
        /** Gefälscht, verändert oder unlesbar. */
        UNGUELTIGER_CODE,
        /** Echter Code, aber älter als erlaubt. Kunde muss einen neuen laden. */
        CODE_VERALTET,
        /** Die Karte gilt noch nicht oder nicht mehr. */
        AUSSERHALB_GUELTIGKEIT,
        /** Die Karte ist gesperrt oder nicht aktiv. */
        GESPERRT
    }

    /**
     * Ergebnis ohne Kartendaten, weil dem Inhalt nicht zu trauen ist.
     *
     * @param urteil Entscheidung
     * @return Ergebnis
     */
    static Kontrollergebnis ohneInhalt(Urteil urteil) {
        return new Kontrollergebnis(urteil, null, null, null);
    }

    /**
     * Ergebnis mit den Angaben aus dem Code.
     *
     * @param urteil Entscheidung
     * @param code geprüfter Inhalt
     * @return Ergebnis
     */
    static Kontrollergebnis mit(Urteil urteil, Kontrollcode code) {
        return new Kontrollergebnis(urteil, code.inhaber(), code.typ(), code.gueltigBis());
    }
}
