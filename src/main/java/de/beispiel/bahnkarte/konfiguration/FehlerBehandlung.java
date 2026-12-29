package de.beispiel.bahnkarte.konfiguration;

import de.beispiel.bahnkarte.karte.application.IdempotenzKonflikt;
import de.beispiel.bahnkarte.karte.application.KarteNichtGefunden;
import de.beispiel.bahnkarte.karte.application.Zahlungsanbieter;
import de.beispiel.bahnkarte.karte.domain.UngueltigeEingabe;
import de.beispiel.bahnkarte.karte.domain.UnzulaessigerStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Übersetzt Fehler einheitlich in das Format "Problem Details" (RFC 9457). */
@RestControllerAdvice
class FehlerBehandlung {

    /**
     * Karte fehlt oder gehört jemand anderem.
     *
     * @param e aufgetretener Fehler
     * @return Status 404
     */
    @ExceptionHandler(KarteNichtGefunden.class)
    ProblemDetail nichtGefunden(KarteNichtGefunden e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /**
     * Eingabe verletzt eine Fachregel.
     *
     * @param e aufgetretener Fehler
     * @return Status 400
     */
    @ExceptionHandler(UngueltigeEingabe.class)
    ProblemDetail ungueltig(UngueltigeEingabe e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /**
     * Aktion passt nicht zum Status oder der Schlüssel wurde doppelt benutzt.
     *
     * @param e aufgetretener Fehler
     * @return Status 409
     */
    @ExceptionHandler({UnzulaessigerStatus.class, IdempotenzKonflikt.class})
    ProblemDetail konflikt(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    /**
     * Zwei gleichzeitige Anfragen: Eine gewinnt, die andere darf es erneut versuchen.
     *
     * @param e aufgetretener Fehler
     * @return Status 409 ohne Datenbankdetails
     */
    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    ProblemDetail gleichzeitig(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Gleichzeitige Änderung, bitte erneut versuchen");
    }

    /**
     * Zahlung ist ungeklärt.
     *
     * @param e aufgetretener Fehler
     * @return Status 503 mit Hinweis zur gefahrlosen Wiederholung
     */
    @ExceptionHandler(Zahlungsanbieter.NichtErreichbar.class)
    ProblemDetail zahlungGestoert(Zahlungsanbieter.NichtErreichbar e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Zahlungsdienst gestört. Bitte mit demselben Idempotency-Key wiederholen.");
    }
}
