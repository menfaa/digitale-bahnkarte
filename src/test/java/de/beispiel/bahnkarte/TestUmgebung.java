package de.beispiel.bahnkarte;

import de.beispiel.bahnkarte.karte.application.BestellAuftrag;
import de.beispiel.bahnkarte.karte.application.KartenAblage;
import de.beispiel.bahnkarte.karte.application.KartenService;
import de.beispiel.bahnkarte.karte.domain.Karte;
import de.beispiel.bahnkarte.karte.domain.KartenStatus;
import de.beispiel.bahnkarte.karte.domain.KartenTyp;
import de.beispiel.bahnkarte.karte.domain.Kartennummer;
import de.beispiel.bahnkarte.kontrolle.application.KontrollService;
import de.beispiel.bahnkarte.kontrolle.domain.KontrollcodePruefer;
import de.beispiel.bahnkarte.kontrolle.domain.KontrollcodeSignierer;
import de.beispiel.bahnkarte.zahlung.SimulierterZahlungsanbieter;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Baut den kompletten Anwendungskern ohne Spring und ohne Datenbank auf. */
public class TestUmgebung {

    public final StellbareUhr uhr = new StellbareUhr(Instant.parse("2026-01-10T08:00:00Z"));
    public final Map<Kartennummer, Karte> gespeichert = new HashMap<>();
    public final List<Object> ereignisse = new ArrayList<>();
    public final List<String> abbuchungen = new ArrayList<>();
    public final KartenService karten;
    public final KontrollcodePruefer pruefer;
    public final KontrollService kontrolle;

    public TestUmgebung() {
        SimulierterZahlungsanbieter anbieter = new SimulierterZahlungsanbieter();
        karten = new KartenService(new SpeicherAblage(), (referenz, betrag, token) -> {
            var ergebnis = anbieter.abbuchen(referenz, betrag, token);
            abbuchungen.add(referenz);
            return ergebnis;
        }, ereignisse::add, uhr);
        KeyPair paar = schluesselpaar();
        pruefer = new KontrollcodePruefer(paar.getPublic(), uhr);
        kontrolle = new KontrollService(karten, new KontrollcodeSignierer(paar.getPrivate()), pruefer, uhr);
    }

    public BestellAuftrag auftrag(String schluessel, String token) {
        return auftrag(schluessel, token, KartenTyp.BASIS_25);
    }

    public BestellAuftrag auftrag(String schluessel, String token, KartenTyp typ) {
        return new BestellAuftrag("anna", "Anna Müller", "anna@example.org", typ,
                LocalDate.of(2026, 1, 10), token, schluessel);
    }

    private static KeyPair schluesselpaar() {
        try {
            return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private class SpeicherAblage implements KartenAblage {
        @Override
        public Karte speichern(Karte karte) {
            gespeichert.put(karte.nummer(), karte);
            return karte;
        }

        @Override
        public Optional<Karte> finde(Kartennummer nummer) {
            return Optional.ofNullable(gespeichert.get(nummer));
        }

        @Override
        public Optional<Karte> findeBestellung(String kundeId, String schluessel) {
            return gespeichert.values().stream()
                    .filter(k -> k.kundeId().equals(kundeId) && k.idempotenzschluessel().equals(schluessel))
                    .findFirst();
        }

        @Override
        public List<Kartennummer> gesperrtSeit(Instant zeitpunkt) {
            return gespeichert.values().stream()
                    .filter(k -> k.status() == KartenStatus.GESPERRT && !k.gesperrtAm().isBefore(zeitpunkt))
                    .map(Karte::nummer).toList();
        }
    }

    public static class StellbareUhr extends Clock {
        private Instant jetzt;

        StellbareUhr(Instant start) {
            this.jetzt = start;
        }

        public void vor(Duration dauer) {
            jetzt = jetzt.plus(dauer);
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("Europe/Berlin");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(jetzt, zone);
        }

        @Override
        public Instant instant() {
            return jetzt;
        }
    }
}
