package de.beispiel.bahnkarte.kontrolle.application;

import de.beispiel.bahnkarte.karte.application.KartenService;
import de.beispiel.bahnkarte.karte.domain.Karte;
import de.beispiel.bahnkarte.karte.domain.KartenStatus;
import de.beispiel.bahnkarte.karte.domain.Kartennummer;
import de.beispiel.bahnkarte.karte.domain.UnzulaessigerStatus;
import de.beispiel.bahnkarte.kontrolle.domain.Kontrollcode;
import de.beispiel.bahnkarte.kontrolle.domain.KontrollcodePruefer;
import de.beispiel.bahnkarte.kontrolle.domain.KontrollcodeSignierer;
import de.beispiel.bahnkarte.kontrolle.domain.Kontrollergebnis;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Anwendungsfälle rund um die Kontrolle: Codes ausstellen, prüfen und die Sperrliste liefern. */
public class KontrollService {

    /** So lange funktioniert ein Code ohne Netz auf dem Handy des Kunden. */
    public static final Duration CODE_LAUFZEIT = Duration.ofHours(24);
    /** Sicherheitsabstand für abweichende Uhren auf Kontrollgeräten. */
    private static final Duration PUFFER = Duration.ofHours(1);

    /**
     * Code zum Anzeigen auf dem Handy.
     *
     * @param code signierter Text für den QR-Code
     * @param gueltigBis Zeitpunkt, ab dem ein neuer Code nötig ist
     */
    public record AusgestellterCode(String code, Instant gueltigBis) {
    }

    private final KartenService karten;
    private final KontrollcodeSignierer signierer;
    private final KontrollcodePruefer pruefer;
    private final Clock uhr;

    /**
     * Verbindet den Anwendungsfall mit seinen Bausteinen.
     *
     * @param karten Zugriff auf Karten und ihren Status
     * @param signierer signiert neue Codes
     * @param pruefer prüft vorgezeigte Codes
     * @param uhr Zeitquelle
     */
    public KontrollService(KartenService karten, KontrollcodeSignierer signierer,
                           KontrollcodePruefer pruefer, Clock uhr) {
        this.karten = karten;
        this.signierer = signierer;
        this.pruefer = pruefer;
        this.uhr = uhr;
    }

    /**
     * Stellt einen Code für eine eigene, aktive Karte aus.
     *
     * @param nummer Kartennummer
     * @param kundeId angemeldeter Kunde
     * @return Code mit Ablaufzeit nach {@link #CODE_LAUFZEIT}
     * @throws UnzulaessigerStatus wenn die Karte nicht aktiv ist
     */
    public AusgestellterCode ausstellen(Kartennummer nummer, String kundeId) {
        Karte karte = karten.holenFuerKunde(nummer, kundeId);
        if (karte.status() != KartenStatus.AKTIV) {
            throw new UnzulaessigerStatus("Für diese Karte wird kein Code ausgestellt");
        }
        Instant bis = uhr.instant().plus(CODE_LAUFZEIT);
        String code = signierer.signieren(new Kontrollcode(karte.nummer().wert(), karte.inhaber(),
                karte.typ().name(), karte.gueltigAb(), karte.gueltigBis(), bis));
        return new AusgestellterCode(code, bis);
    }

    /**
     * Online-Prüfung mit aktuellem Kartenstatus.
     *
     * @param code gelesener Inhalt des QR-Codes
     * @return Urteil mit Angaben zur Karte
     */
    public Kontrollergebnis pruefen(String code) {
        return pruefer.pruefen(code, nummer -> !karten.istAktiv(new Kartennummer(nummer)));
    }

    /**
     * Sperrliste für die Offline-Prüfung. Gesperrte Karten bekommen keine neuen Codes,
     * daher genügen Sperrungen, deren letzter Code noch laufen kann. Die Liste bleibt so klein.
     *
     * @return Kartennummern der letzten 25 Stunden
     */
    public List<String> sperrliste() {
        Instant seit = uhr.instant().minus(CODE_LAUFZEIT).minus(PUFFER);
        return karten.gesperrtSeit(seit).stream().map(Kartennummer::wert).toList();
    }
}
