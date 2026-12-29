package de.beispiel.bahnkarte.karte.adapter.persistenz;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Tabellenzeile einer Karte. Enthält absichtlich keine Fachlogik, die steht in
 * {@link de.beispiel.bahnkarte.karte.domain.Karte} (ADR-002).
 */
@Entity
@Table(name = "karte")
class KarteEntity {

    /** Primärschlüssel. */
    @Id
    String kartennummer;

    /** Anmeldename des Kunden. */
    @Column(name = "kunde_id")
    String kundeId;

    /** Name auf der Karte. */
    String inhaber;

    /** Adresse für die Bestätigung. */
    String email;

    /** Name des Kartentyps als Text, lesbar in der Datenbank. */
    String typ;

    /** Erster Gültigkeitstag. */
    @Column(name = "gueltig_ab")
    LocalDate gueltigAb;

    /** Letzter Gültigkeitstag. */
    @Column(name = "gueltig_bis")
    LocalDate gueltigBis;

    /** Name des Status als Text. */
    String status;

    /** Zeitpunkt der Sperrung oder {@code null}. */
    @Column(name = "gesperrt_am")
    Instant gesperrtAm;

    /** Zusammen mit dem Kunden eindeutig, verhindert doppelte Bestellungen. */
    String idempotenzschluessel;

    /** Optimistisches Sperren. Null bedeutet: noch nicht gespeichert. */
    @Version
    Long version;

    /** Wird von JPA benötigt. */
    protected KarteEntity() {
    }
}
