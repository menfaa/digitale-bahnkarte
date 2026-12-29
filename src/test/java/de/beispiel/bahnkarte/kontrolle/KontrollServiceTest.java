package de.beispiel.bahnkarte.kontrolle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.beispiel.bahnkarte.TestUmgebung;
import de.beispiel.bahnkarte.karte.domain.Karte;
import de.beispiel.bahnkarte.kontrolle.domain.Kontrollergebnis;
import de.beispiel.bahnkarte.kontrolle.domain.Kontrollergebnis.Urteil;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Prüft Fälschungsschutz, Ablauf und Sperrung der Kontrollcodes, online und offline. */
class KontrollServiceTest {

    private final TestUmgebung umgebung = new TestUmgebung();
    private final Karte karte = umgebung.karten.bestellen(umgebung.auftrag("schluessel-1", "tok_ok"));
    private final String code = umgebung.kontrolle.ausstellen(karte.nummer(), "anna").code();

    @Test
    void gueltigerCodeNenntDenInhaber() {
        Kontrollergebnis ergebnis = umgebung.kontrolle.pruefen(code);

        assertEquals(Urteil.GUELTIG, ergebnis.urteil());
        assertEquals("Anna Müller", ergebnis.inhaber());
    }

    @Test
    void veraenderterNameWirdErkannt() {
        String[] teile = code.split("\\.");
        String inhalt = new String(Base64.getUrlDecoder().decode(teile[0]), StandardCharsets.UTF_8);
        String gefaelscht = Base64.getUrlEncoder().withoutPadding().encodeToString(
                inhalt.replace("Anna", "Ben").getBytes(StandardCharsets.UTF_8)) + "." + teile[1];

        assertEquals(Urteil.UNGUELTIGER_CODE, umgebung.kontrolle.pruefen(gefaelscht).urteil());
        assertEquals(Urteil.UNGUELTIGER_CODE, umgebung.kontrolle.pruefen("irgendwas").urteil());
    }

    @Test
    void bildschirmfotoIstNach24StundenWertlos() {
        umgebung.uhr.vor(Duration.ofHours(24));

        assertEquals(Urteil.CODE_VERALTET, umgebung.kontrolle.pruefen(code).urteil());
    }

    @Test
    void gesperrteKarteFaelltOnlineUndOfflineAuf() {
        umgebung.karten.sperren(karte.nummer());
        List<String> sperrliste = umgebung.kontrolle.sperrliste();

        assertEquals(Urteil.GESPERRT, umgebung.kontrolle.pruefen(code).urteil());
        assertEquals(Urteil.GESPERRT, umgebung.pruefer.pruefen(code, sperrliste::contains).urteil());
        assertThrows(IllegalStateException.class,
                () -> umgebung.kontrolle.ausstellen(karte.nummer(), "anna"));
    }

    @Test
    void alteSperrungenVerlassenDieSperrliste() {
        umgebung.karten.sperren(karte.nummer());
        umgebung.uhr.vor(Duration.ofHours(26));

        assertTrue(umgebung.kontrolle.sperrliste().isEmpty());
        assertEquals(Urteil.CODE_VERALTET, umgebung.pruefer.pruefen(code, n -> false).urteil());
    }

    @Test
    void offlinePruefungIstSchnellGenug() {
        umgebung.pruefer.pruefen(code, n -> false);
        long start = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            umgebung.pruefer.pruefen(code, n -> false);
        }
        long millisProPruefung = (System.nanoTime() - start) / 100 / 1_000_000;

        assertTrue(millisProPruefung < 100, "Prüfung dauert " + millisProPruefung + " ms");
    }
}
