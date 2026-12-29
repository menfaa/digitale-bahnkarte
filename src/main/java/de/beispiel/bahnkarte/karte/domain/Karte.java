package de.beispiel.bahnkarte.karte.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Aggregat "Karte". Alle Statuswechsel laufen über Methoden dieser Klasse,
 * damit ungültige Übergänge gar nicht erst möglich sind.
 * Bewusst ohne Spring- und JPA-Annotationen (siehe ADR-002).
 */
public final class Karte {

    private final Kartennummer nummer;
    private final String kundeId;
    private final String inhaber;
    private final String email;
    private final KartenTyp typ;
    private final LocalDate gueltigAb;
    private final LocalDate gueltigBis;
    private final String idempotenzschluessel;
    private final Long version;
    private KartenStatus status;
    private Instant gesperrtAm;

    /**
     * Stellt eine gespeicherte Karte wieder her. Für neue Karten: {@link #bestellen}.
     *
     * @param nummer eindeutige Kartennummer
     * @param kundeId Anmeldename des Kunden, dem die Karte gehört
     * @param inhaber Name, der bei der Kontrolle mit dem Ausweis verglichen wird
     * @param email Adresse für die Bestätigung
     * @param typ Kartentyp mit Preis und Rabatt
     * @param gueltigAb erster Gültigkeitstag
     * @param gueltigBis letzter Gültigkeitstag, einschließlich
     * @param status aktueller Status
     * @param gesperrtAm Zeitpunkt der Sperrung oder {@code null}
     * @param idempotenzschluessel Schlüssel der Bestellung, erkennt Wiederholungen
     * @param version Version für optimistisches Sperren, {@code null} vor dem ersten Speichern
     */
    public Karte(Kartennummer nummer, String kundeId, String inhaber, String email, KartenTyp typ,
                 LocalDate gueltigAb, LocalDate gueltigBis, KartenStatus status,
                 Instant gesperrtAm, String idempotenzschluessel, Long version) {
        this.nummer = Objects.requireNonNull(nummer);
        this.kundeId = Objects.requireNonNull(kundeId);
        this.inhaber = Objects.requireNonNull(inhaber);
        this.email = Objects.requireNonNull(email);
        this.typ = Objects.requireNonNull(typ);
        this.gueltigAb = Objects.requireNonNull(gueltigAb);
        this.gueltigBis = Objects.requireNonNull(gueltigBis);
        this.status = Objects.requireNonNull(status);
        this.gesperrtAm = gesperrtAm;
        this.idempotenzschluessel = Objects.requireNonNull(idempotenzschluessel);
        this.version = version;
    }

    /**
     * Legt eine neue Karte im Status {@link KartenStatus#BESTELLT} an. Sie gilt ein Jahr.
     *
     * @param kundeId Anmeldename des Kunden, dem die Karte gehört
     * @param inhaber Name, der bei der Kontrolle mit dem Ausweis verglichen wird
     * @param email Adresse für die Bestätigung
     * @param typ Kartentyp mit Preis und Rabatt
     * @param gueltigAb erster Gültigkeitstag
     * @param heute heutiges Datum, wird für die Prüfung des Gültigkeitsbeginns gebraucht
     * @param idempotenzschluessel Schlüssel der Bestellung, erkennt Wiederholungen
     * @return die neue, noch nicht gespeicherte Karte
     * @throws UngueltigeEingabe wenn der Beginn in der Vergangenheit oder mehr als 6 Monate voraus liegt
     */
    public static Karte bestellen(String kundeId, String inhaber, String email, KartenTyp typ,
                                  LocalDate gueltigAb, LocalDate heute, String idempotenzschluessel) {
        if (gueltigAb.isBefore(heute) || gueltigAb.isAfter(heute.plusMonths(6))) {
            throw new UngueltigeEingabe("Gültigkeitsbeginn muss zwischen heute und in 6 Monaten liegen");
        }
        LocalDate gueltigBis = gueltigAb.plusYears(1).minusDays(1);
        return new Karte(Kartennummer.neu(), kundeId, inhaber, email, typ, gueltigAb, gueltigBis,
                KartenStatus.BESTELLT, null, idempotenzschluessel, null);
    }

    /**
     * Schaltet die Karte nach erfolgreicher Zahlung frei.
     *
     * @throws UnzulaessigerStatus wenn die Karte nicht im Status {@link KartenStatus#BESTELLT} ist
     */
    public void aktivieren() {
        nurAus(KartenStatus.BESTELLT);
        status = KartenStatus.AKTIV;
    }

    /**
     * Vermerkt eine abgelehnte Zahlung.
     *
     * @throws UnzulaessigerStatus wenn die Karte nicht im Status {@link KartenStatus#BESTELLT} ist
     */
    public void zahlungAblehnen() {
        nurAus(KartenStatus.BESTELLT);
        status = KartenStatus.ZAHLUNG_ABGELEHNT;
    }

    /**
     * Sperrt eine aktive Karte endgültig.
     *
     * @param zeitpunkt Zeitpunkt der Sperrung, bestimmt die Dauer auf der Sperrliste
     * @throws UnzulaessigerStatus wenn die Karte nicht im Status {@link KartenStatus#AKTIV} ist
     */
    public void sperren(Instant zeitpunkt) {
        nurAus(KartenStatus.AKTIV);
        status = KartenStatus.GESPERRT;
        gesperrtAm = zeitpunkt;
    }

    /** Stellt sicher, dass ein Statuswechsel nur aus dem erwarteten Status möglich ist. */
    private void nurAus(KartenStatus erwartet) {
        if (status != erwartet) {
            throw new UnzulaessigerStatus("Im Status " + status + " nicht erlaubt");
        }
    }

    /** {@return eindeutige Kartennummer} */
    public Kartennummer nummer() { return nummer; }
    /** {@return Anmeldename des Kunden, dem die Karte gehört} */
    public String kundeId() { return kundeId; }
    /** {@return Name, der bei der Kontrolle mit dem Ausweis verglichen wird} */
    public String inhaber() { return inhaber; }
    /** {@return Adresse für die Bestätigung} */
    public String email() { return email; }
    /** {@return Kartentyp mit Preis und Rabatt} */
    public KartenTyp typ() { return typ; }
    /** {@return erster Gültigkeitstag} */
    public LocalDate gueltigAb() { return gueltigAb; }
    /** {@return letzter Gültigkeitstag, einschließlich} */
    public LocalDate gueltigBis() { return gueltigBis; }
    /** {@return aktueller Status} */
    public KartenStatus status() { return status; }
    /** {@return Zeitpunkt der Sperrung oder {@code null}} */
    public Instant gesperrtAm() { return gesperrtAm; }
    /** {@return Schlüssel der Bestellung, erkennt Wiederholungen} */
    public String idempotenzschluessel() { return idempotenzschluessel; }
    /** {@return Version für optimistisches Sperren, {@code null} vor dem ersten Speichern} */
    public Long version() { return version; }
}
