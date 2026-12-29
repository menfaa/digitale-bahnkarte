package de.beispiel.bahnkarte.kontrolle.adapter;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import de.beispiel.bahnkarte.karte.domain.Kartennummer;
import de.beispiel.bahnkarte.kontrolle.application.KontrollService;
import de.beispiel.bahnkarte.kontrolle.domain.Kontrollergebnis;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.Principal;
import java.security.PublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** REST-Schnittstelle für Kontrollcodes und Kontrollen. */
@RestController
class KontrollController {

    /**
     * Anfrage des Zugpersonals.
     *
     * @param code gelesener Inhalt des QR-Codes
     */
    record PruefAnfrage(@NotBlank @Size(max = 2000) String code) {
    }

    /**
     * Alles, was ein Kontrollgerät ohne Netz braucht. Enthält keine Personendaten.
     *
     * @param oeffentlicherSchluessel Schlüssel zum Prüfen der Signatur, Base64-kodiert
     * @param sperrliste zuletzt gesperrte Kartennummern
     * @param erstelltAm Zeitpunkt des Abrufs
     */
    record OfflinePaket(String oeffentlicherSchluessel, List<String> sperrliste, Instant erstelltAm) {
    }

    private final KontrollService kontrolle;
    private final PublicKey oeffentlicherSchluessel;

    /**
     * Erzeugt den Controller.
     *
     * @param kontrolle Anwendungsfälle der Kontrolle
     * @param oeffentlicherSchluessel Schlüssel für das Offline-Paket
     */
    KontrollController(KontrollService kontrolle, PublicKey oeffentlicherSchluessel) {
        this.kontrolle = kontrolle;
        this.oeffentlicherSchluessel = oeffentlicherSchluessel;
    }

    /**
     * Liefert den Code als Text.
     *
     * @param nummer Kartennummer
     * @param kunde angemeldeter Kunde
     * @return Code mit Ablaufzeit
     */
    @GetMapping("/api/karten/{nummer}/kontrollcode")
    KontrollService.AusgestellterCode code(@PathVariable("nummer") String nummer, Principal kunde) {
        return kontrolle.ausstellen(new Kartennummer(nummer), kunde.getName());
    }

    /**
     * Liefert denselben Inhalt als QR-Bild. Darf nicht zwischengespeichert werden.
     *
     * @param nummer Kartennummer
     * @param kunde angemeldeter Kunde
     * @return PNG mit 480 × 480 Pixeln
     * @throws WriterException wenn sich der QR-Code nicht erzeugen lässt
     * @throws IOException wenn sich das Bild nicht schreiben lässt
     */
    @GetMapping("/api/karten/{nummer}/kontrollcode.png")
    ResponseEntity<byte[]> qrCode(@PathVariable("nummer") String nummer, Principal kunde)
            throws WriterException, IOException {
        String code = kontrolle.ausstellen(new Kartennummer(nummer), kunde.getName()).code();
        BitMatrix matrix = new QRCodeWriter().encode(code, BarcodeFormat.QR_CODE, 480, 480);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", png);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.noStore()).body(png.toByteArray());
    }

    /**
     * Prüft einen Code online.
     *
     * @param anfrage gelesener Code
     * @return Urteil, auch bei ungültigem Code mit Status 200
     */
    @PostMapping("/api/kontrolle")
    Kontrollergebnis pruefen(@Valid @RequestBody PruefAnfrage anfrage) {
        return kontrolle.pruefen(anfrage.code());
    }

    /**
     * Lädt die Kontroll-App regelmäßig, solange sie Netz hat.
     *
     * @return Schlüssel und Sperrliste
     */
    @GetMapping("/api/kontrolle/offline-paket")
    OfflinePaket offlinePaket() {
        return new OfflinePaket(Base64.getEncoder().encodeToString(oeffentlicherSchluessel.getEncoded()),
                kontrolle.sperrliste(), Instant.now());
    }
}
