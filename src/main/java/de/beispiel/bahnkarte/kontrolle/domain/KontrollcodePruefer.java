package de.beispiel.bahnkarte.kontrolle.domain;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Base64;
import java.util.function.Predicate;

/**
 * Prüft Codes nur mit öffentlichem Schlüssel und Sperrauskunft.
 * Dieselbe Klasse könnte unverändert in einer Android-App des Zugpersonals offline laufen.
 */
public class KontrollcodePruefer {

    private final PublicKey schluessel;
    private final Clock uhr;

    /**
     * Erzeugt den Prüfer.
     *
     * @param schluessel öffentlicher Ed25519-Schlüssel
     * @param uhr Zeitquelle für Ablaufprüfungen
     */
    public KontrollcodePruefer(PublicKey schluessel, Clock uhr) {
        this.schluessel = schluessel;
        this.uhr = uhr;
    }

    /**
     * Prüft in dieser Reihenfolge: Signatur, Sperrung, Gültigkeit der Karte, Alter des Codes.
     * Wirft nie eine Ausnahme wegen eines fehlerhaften Codes.
     *
     * @param code gelesener Inhalt des QR-Codes
     * @param istGesperrt Auskunft zur Kartennummer, online oder aus der Sperrliste
     * @return Urteil mit Angaben zur Karte
     */
    public Kontrollergebnis pruefen(String code, Predicate<String> istGesperrt) {
        Kontrollcode inhalt;
        try {
            inhalt = lesenUndSignaturPruefen(code);
        } catch (GeneralSecurityException | RuntimeException e) {
            return Kontrollergebnis.ohneInhalt(Kontrollergebnis.Urteil.UNGUELTIGER_CODE);
        }
        LocalDate heute = LocalDate.now(uhr);
        if (istGesperrt.test(inhalt.kartennummer())) {
            return Kontrollergebnis.mit(Kontrollergebnis.Urteil.GESPERRT, inhalt);
        }
        if (heute.isBefore(inhalt.gueltigAb()) || heute.isAfter(inhalt.gueltigBis())) {
            return Kontrollergebnis.mit(Kontrollergebnis.Urteil.AUSSERHALB_GUELTIGKEIT, inhalt);
        }
        if (!uhr.instant().isBefore(inhalt.codeGueltigBis())) {
            return Kontrollergebnis.mit(Kontrollergebnis.Urteil.CODE_VERALTET, inhalt);
        }
        return Kontrollergebnis.mit(Kontrollergebnis.Urteil.GUELTIG, inhalt);
    }

    /** Liest den Inhalt erst, nachdem die Signatur geprüft ist. */
    private Kontrollcode lesenUndSignaturPruefen(String code) throws GeneralSecurityException {
        String[] teile = code.split("\\.", -1);
        if (teile.length != 2) {
            throw new IllegalArgumentException("Unbekanntes Codeformat");
        }
        byte[] inhalt = Base64.getUrlDecoder().decode(teile[0]);
        Signature signatur = Signature.getInstance("Ed25519");
        signatur.initVerify(schluessel);
        signatur.update(inhalt);
        if (!signatur.verify(Base64.getUrlDecoder().decode(teile[1]))) {
            throw new IllegalArgumentException("Signatur falsch");
        }
        return Kontrollcode.ausText(new String(inhalt, StandardCharsets.UTF_8));
    }
}
