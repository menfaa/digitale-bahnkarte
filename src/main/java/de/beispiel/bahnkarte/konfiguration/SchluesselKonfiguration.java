package de.beispiel.bahnkarte.konfiguration;

import de.beispiel.bahnkarte.kontrolle.domain.KontrollcodePruefer;
import de.beispiel.bahnkarte.kontrolle.domain.KontrollcodeSignierer;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Clock;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Stellt das Schlüsselpaar für die Kontrollcodes bereit. */
@Configuration
class SchluesselKonfiguration {

    /**
     * Lokal: neues Schlüsselpaar bei jedem Start.
     *
     * @return zufälliges Schlüsselpaar. Codes von vor einem Neustart werden dadurch ungültig.
     * @throws GeneralSecurityException wenn Java kein Ed25519 unterstützt
     */
    @Bean
    @Profile("!prod")
    KeyPair entwicklungsSchluessel() throws GeneralSecurityException {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    /**
     * Produktion: Schlüssel aus dem Secret-Store. Fehlen sie, startet die Anwendung nicht.
     *
     * @param privat privater Schlüssel, PKCS#8 und Base64
     * @param oeffentlich öffentlicher Schlüssel, X.509 und Base64
     * @return festes Schlüsselpaar
     * @throws GeneralSecurityException wenn ein Schlüssel nicht lesbar ist
     */
    @Bean
    @Profile("prod")
    KeyPair produktivSchluessel(@Value("${bahnkarte.signatur.privat}") String privat,
                                @Value("${bahnkarte.signatur.oeffentlich}") String oeffentlich)
            throws GeneralSecurityException {
        KeyFactory fabrik = KeyFactory.getInstance("Ed25519");
        Base64.Decoder base64 = Base64.getDecoder();
        return new KeyPair(fabrik.generatePublic(new X509EncodedKeySpec(base64.decode(oeffentlich))),
                fabrik.generatePrivate(new PKCS8EncodedKeySpec(base64.decode(privat))));
    }

    /**
     * Gibt nur den öffentlichen Teil weiter.
     *
     * @param paar Schlüsselpaar
     * @return öffentlicher Schlüssel
     */
    @Bean
    PublicKey oeffentlicherSchluessel(KeyPair paar) {
        return paar.getPublic();
    }

    /**
     * Erzeugt den Signierer mit dem privaten Schlüssel.
     *
     * @param paar Schlüsselpaar
     * @return Signierer
     */
    @Bean
    KontrollcodeSignierer signierer(KeyPair paar) {
        return new KontrollcodeSignierer(paar.getPrivate());
    }

    /**
     * Erzeugt den Prüfer mit dem öffentlichen Schlüssel.
     *
     * @param paar Schlüsselpaar
     * @param uhr Zeitquelle
     * @return Prüfer
     */
    @Bean
    KontrollcodePruefer pruefer(KeyPair paar, Clock uhr) {
        return new KontrollcodePruefer(paar.getPublic(), uhr);
    }
}
