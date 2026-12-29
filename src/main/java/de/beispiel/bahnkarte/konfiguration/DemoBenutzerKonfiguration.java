package de.beispiel.bahnkarte.konfiguration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * Stellt die Benutzer aus {@link DemoBenutzer} für die Anmeldung bereit.
 *
 * <p>Nur zum Ausprobieren. In Produktion übernimmt das ein OIDC-Anbieter (ADR-006).
 */
@Configuration
@Profile("!prod")
@EnableConfigurationProperties(DemoBenutzer.class)
class DemoBenutzerKonfiguration {

    /**
     * Legt die Benutzer im Arbeitsspeicher an.
     *
     * @param demo Inhalt der Konfigurationsdatei
     * @return Verzeichnis der Benutzer
     */
    @Bean
    UserDetailsService demoBenutzer(DemoBenutzer demo) {
        return new InMemoryUserDetailsManager(demo.benutzer().stream()
                .map(e -> User.withUsername(e.name())
                        .password(e.passwortFuerSpring())
                        .roles(e.rolle().name())
                        .build())
                .toArray(UserDetails[]::new));
    }
}
