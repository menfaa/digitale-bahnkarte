package de.beispiel.bahnkarte.karte.adapter.persistenz;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Datenbankzugriff über Spring Data. Die Umsetzung erzeugt Spring zur Laufzeit. */
interface KarteJpaRepository extends JpaRepository<KarteEntity, String> {

    /**
     * Sucht eine Bestellung über den eindeutigen Schlüssel.
     *
     * @param kundeId Kunde
     * @param idempotenzschluessel Schlüssel der Bestellung
     * @return Tabellenzeile oder leer
     */
    Optional<KarteEntity> findByKundeIdAndIdempotenzschluessel(String kundeId, String idempotenzschluessel);

    /**
     * Lädt nur die Nummern, nicht die ganzen Karten.
     *
     * @param seit frühester Zeitpunkt der Sperrung
     * @return Kartennummern
     */
    @Query("select k.kartennummer from KarteEntity k where k.status = 'GESPERRT' and k.gesperrtAm >= :seit")
    List<String> gesperrtSeit(@Param("seit") Instant seit);
}
