package de.beispiel.bahnkarte.karte;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.beispiel.bahnkarte.TestUmgebung;
import de.beispiel.bahnkarte.karte.application.IdempotenzKonflikt;
import de.beispiel.bahnkarte.karte.application.KarteNichtGefunden;
import de.beispiel.bahnkarte.karte.application.Zahlungsanbieter;
import de.beispiel.bahnkarte.karte.domain.Karte;
import de.beispiel.bahnkarte.karte.domain.KartenStatus;
import de.beispiel.bahnkarte.karte.domain.KartenTyp;
import de.beispiel.bahnkarte.karte.domain.Kartennummer;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Prüft Bestellung, Zahlung und Zugriffsschutz ohne Spring und Datenbank. */
class KartenServiceTest {

    private final TestUmgebung umgebung = new TestUmgebung();

    @Test
    void bezahlteBestellungErgibtAktiveKarteFuerEinJahr() {
        Karte karte = umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_ok"));

        assertEquals(KartenStatus.AKTIV, karte.status());
        assertEquals(LocalDate.of(2027, 1, 9), karte.gueltigBis());
        assertEquals(1, umgebung.ereignisse.size());
    }

    @Test
    void doppelteAnfrageBuchtNurEinmal() {
        Karte erste = umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_ok"));
        Karte zweite = umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_ok"));

        assertEquals(erste.nummer(), zweite.nummer());
        assertEquals(1, umgebung.abbuchungen.size());
        assertEquals(1, umgebung.ereignisse.size());
    }

    @Test
    void nachTimeoutWirdDieselbeBestellungFortgesetzt() {
        assertThrows(Zahlungsanbieter.NichtErreichbar.class,
                () -> umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_timeout")));

        Karte karte = umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_ok"));

        assertEquals(KartenStatus.AKTIV, karte.status());
        assertEquals(1, umgebung.gespeichert.size());
    }

    @Test
    void abgelehnteZahlungAktiviertNicht() {
        Karte karte = umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_abgelehnt"));

        assertEquals(KartenStatus.ZAHLUNG_ABGELEHNT, karte.status());
        assertTrue(umgebung.ereignisse.isEmpty());
    }

    @Test
    void gleicherSchluesselMitAnderemInhaltIstEinKonflikt() {
        umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_ok"));

        assertThrows(IdempotenzKonflikt.class, () -> umgebung.karten.bestellen(
                umgebung.auftrag("schluessel-1", "tok_ok", KartenTyp.KOMFORT_50)));
    }

    @Test
    void fremdeKarteIstNichtSichtbar() {
        Karte karte = umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_ok"));

        assertThrows(KarteNichtGefunden.class, () -> umgebung.karten.holenFuerKunde(karte.nummer(), "ben"));
    }

    @Test
    void kartennummerErkenntZahlendreher() {
        for (int i = 0; i < 1_000; i++) {
            String nummer = Kartennummer.neu().wert();
            char letzte = nummer.charAt(18);
            String falsch = nummer.substring(0, 18) + (char) ('0' + (letzte - '0' + 1) % 10);
            assertThrows(IllegalArgumentException.class, () -> new Kartennummer(falsch));
        }
    }
}
