package de.beispiel.bahnkarte.kontrolle.domain;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;

/** Signiert Codes mit Ed25519. Der private Schlüssel verlässt den Server nie. */
public class KontrollcodeSignierer {

    private final PrivateKey schluessel;

    /**
     * Erzeugt den Signierer.
     *
     * @param schluessel privater Ed25519-Schlüssel
     */
    public KontrollcodeSignierer(PrivateKey schluessel) {
        this.schluessel = schluessel;
    }

    /**
     * Signiert einen Code.
     *
     * @param code Inhalt des Codes
     * @return {@code Inhalt.Signatur}, beide Teile Base64-kodiert und für URLs geeignet
     */
    public String signieren(Kontrollcode code) {
        try {
            byte[] inhalt = code.alsText().getBytes(StandardCharsets.UTF_8);
            Signature signatur = Signature.getInstance("Ed25519");
            signatur.initSign(schluessel);
            signatur.update(inhalt);
            Base64.Encoder base64 = Base64.getUrlEncoder().withoutPadding();
            return base64.encodeToString(inhalt) + "." + base64.encodeToString(signatur.sign());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Signieren fehlgeschlagen", e);
        }
    }
}
