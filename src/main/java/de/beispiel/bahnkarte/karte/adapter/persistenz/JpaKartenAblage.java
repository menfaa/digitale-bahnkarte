package de.beispiel.bahnkarte.karte.adapter.persistenz;

import de.beispiel.bahnkarte.karte.application.KartenAblage;
import de.beispiel.bahnkarte.karte.domain.Karte;
import de.beispiel.bahnkarte.karte.domain.KartenStatus;
import de.beispiel.bahnkarte.karte.domain.KartenTyp;
import de.beispiel.bahnkarte.karte.domain.Kartennummer;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * Adapter: setzt den Port {@link KartenAblage} mit JPA um.
 *
 * <p>Übersetzt zwischen {@link Karte} und {@link KarteEntity}, damit der Kern nichts von JPA weiß.
 */
@Repository
class JpaKartenAblage implements KartenAblage {

    private final KarteJpaRepository jpa;

    /**
     * Erzeugt den Adapter.
     *
     * @param jpa Zugriff auf die Tabelle
     */
    JpaKartenAblage(KarteJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Karte speichern(Karte karte) {
        return zuDomaene(jpa.saveAndFlush(zuEntity(karte)));
    }

    @Override
    public Optional<Karte> finde(Kartennummer nummer) {
        return jpa.findById(nummer.wert()).map(JpaKartenAblage::zuDomaene);
    }

    @Override
    public Optional<Karte> findeBestellung(String kundeId, String idempotenzschluessel) {
        return jpa.findByKundeIdAndIdempotenzschluessel(kundeId, idempotenzschluessel)
                .map(JpaKartenAblage::zuDomaene);
    }

    @Override
    public List<Kartennummer> gesperrtSeit(Instant zeitpunkt) {
        return jpa.gesperrtSeit(zeitpunkt).stream().map(Kartennummer::new).toList();
    }

    /** Übersetzt aus dem Kern in die Datenbank. */
    private static KarteEntity zuEntity(Karte k) {
        KarteEntity e = new KarteEntity();
        e.kartennummer = k.nummer().wert();
        e.kundeId = k.kundeId();
        e.inhaber = k.inhaber();
        e.email = k.email();
        e.typ = k.typ().name();
        e.gueltigAb = k.gueltigAb();
        e.gueltigBis = k.gueltigBis();
        e.status = k.status().name();
        e.gesperrtAm = k.gesperrtAm();
        e.idempotenzschluessel = k.idempotenzschluessel();
        e.version = k.version();
        return e;
    }

    /** Übersetzt aus der Datenbank in den Kern. */
    private static Karte zuDomaene(KarteEntity e) {
        return new Karte(new Kartennummer(e.kartennummer), e.kundeId, e.inhaber, e.email,
                KartenTyp.valueOf(e.typ), e.gueltigAb, e.gueltigBis, KartenStatus.valueOf(e.status),
                e.gesperrtAm, e.idempotenzschluessel, e.version);
    }
}
