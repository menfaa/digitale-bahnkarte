package de.beispiel.bahnkarte.karte.adapter.web;

import de.beispiel.bahnkarte.karte.domain.KartenTyp;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * JSON-Anfrage einer Bestellung. Prüft Form und Länge, die Fachregeln prüft der Kern.
 *
 * @param inhaber Name auf der Karte
 * @param email Adresse für die Bestätigung
 * @param typ gewünschter Kartentyp
 * @param gueltigAb gewünschter erster Gültigkeitstag
 * @param zahlungstoken Token des Zahlungsdienstes
 */
record BestellAnfrage(
        @NotBlank @Size(max = 100) String inhaber,
        @NotBlank @Email @Size(max = 200) String email,
        @NotNull KartenTyp typ,
        @NotNull LocalDate gueltigAb,
        @NotBlank @Size(max = 200) String zahlungstoken) {
}
