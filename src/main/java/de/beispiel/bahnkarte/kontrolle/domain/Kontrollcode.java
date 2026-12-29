package de.beispiel.bahnkarte.kontrolle.domain;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Inhalt des QR-Codes. Der Name ist nötig, um ihn offline mit dem Ausweis zu vergleichen (ADR-003).
 *
 * @param kartennummer Nummer der Karte
 * @param inhaber Name für den Ausweisvergleich
 * @param typ Kartentyp
 * @param gueltigAb erster Gültigkeitstag der Karte
 * @param gueltigBis letzter Gültigkeitstag der Karte
 * @param codeGueltigBis Ablauf dieses Codes, unabhängig von der Karte
 */
public record Kontrollcode(String kartennummer, String inhaber, String typ,
                           LocalDate gueltigAb, LocalDate gueltigBis, Instant codeGueltigBis) {

    /** Version des Codeformats. Neue Formate bekommen eine neue Nummer. */
    private static final String FORMAT = "1";

    /** {@return der Inhalt als Text, der signiert wird} */
    String alsText() {
        // Der Name steht zuletzt, damit er das Trennzeichen enthalten darf.
        return String.join("|", FORMAT, kartennummer, typ, gueltigAb.toString(), gueltigBis.toString(),
                Long.toString(codeGueltigBis.getEpochSecond()), inhaber);
    }

    /**
     * Liest den Text wieder ein. Nur nach erfolgreicher Signaturprüfung aufrufen.
     *
     * @param text Ergebnis von {@link #alsText()}
     * @return Inhalt des Codes
     */
    static Kontrollcode ausText(String text) {
        String[] teile = text.split("\\|", 7);
        if (teile.length != 7 || !FORMAT.equals(teile[0])) {
            throw new IllegalArgumentException("Unbekanntes Codeformat");
        }
        return new Kontrollcode(teile[1], teile[6], teile[2], LocalDate.parse(teile[3]),
                LocalDate.parse(teile[4]), Instant.ofEpochSecond(Long.parseLong(teile[5])));
    }
}
