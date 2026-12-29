package de.beispiel.bahnkarte.karte.domain;

import java.security.SecureRandom;

/**
 * Kartennummer "RB-" + 15 Zufallsziffern + Luhn-Prüfziffer.
 * Zufällig statt fortlaufend, damit niemand gültige Nummern erraten kann.
 *
 * @param wert Nummer im Format {@code RB-} mit 16 Ziffern
 */
public record Kartennummer(String wert) {

    private static final SecureRandom ZUFALL = new SecureRandom();

    /**
     * Prüft Format und Prüfziffer.
     *
     * @throws UngueltigeEingabe wenn Format oder Prüfziffer nicht stimmen
     */
    public Kartennummer {
        if (wert == null || !wert.matches("RB-[0-9]{16}") || !luhnKorrekt(wert.substring(3))) {
            throw new UngueltigeEingabe("Ungültige Kartennummer");
        }
    }

    /** {@return eine neue, zufällige Kartennummer mit passender Prüfziffer} */
    public static Kartennummer neu() {
        StringBuilder ziffern = new StringBuilder();
        for (int i = 0; i < 15; i++) {
            ziffern.append(ZUFALL.nextInt(10));
        }
        int pruefziffer = (10 - luhnSumme(ziffern + "0") % 10) % 10;
        return new Kartennummer("RB-" + ziffern + pruefziffer);
    }

    private static boolean luhnKorrekt(String ziffern) {
        return luhnSumme(ziffern) % 10 == 0;
    }

    /**
     * Berechnet die Luhn-Summe: Von rechts wird jede zweite Ziffer verdoppelt.
     * So fallen einzelne Tippfehler und die meisten Zahlendreher auf.
     */
    private static int luhnSumme(String ziffern) {
        int summe = 0;
        for (int i = 0; i < ziffern.length(); i++) {
            int ziffer = ziffern.charAt(ziffern.length() - 1 - i) - '0';
            if (i % 2 == 1) {
                ziffer *= 2;
                if (ziffer > 9) {
                    ziffer -= 9;
                }
            }
            summe += ziffer;
        }
        return summe;
    }

    @Override
    public String toString() {
        return wert;
    }
}
