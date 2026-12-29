package de.beispiel.bahnkarte.konfiguration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/** Legt fest, wer welche Adresse aufrufen darf. Was nicht ausdrücklich erlaubt ist, bleibt gesperrt. */
@Configuration
class SicherheitsKonfiguration {

    /**
     * Regeln für alle Anfragen. Die Reihenfolge zählt: Die erste passende Regel gewinnt.
     *
     * @param http Baukasten von Spring Security
     * @param umgebung liefert das aktive Profil
     * @return fertige Filterkette
     * @throws Exception wenn die Konfiguration fehlerhaft ist
     */
    @Bean
    SecurityFilterChain sicherheit(HttpSecurity http, Environment umgebung) throws Exception {
        // Die Startseite dient nur zum Ausprobieren und ist deshalb in Produktion gesperrt.
        boolean demo = !umgebung.acceptsProfiles(Profiles.of("prod"));
        return http
                // Zustandslose API ohne Cookies: CSRF-Schutz wird hier nicht benötigt.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(regeln -> {
                    if (demo) {
                        regeln.requestMatchers("/", "/index.html").permitAll();
                    }
                    regeln.requestMatchers("/actuator/health/**", "/error").permitAll()
                            .requestMatchers("/api/ich").authenticated()
                            .requestMatchers(HttpMethod.POST, "/api/karten/*/sperrung").hasRole("SERVICE")
                            .requestMatchers("/api/karten/**").hasRole("KUNDE")
                            .requestMatchers("/api/kontrolle/**").hasRole("ZUGPERSONAL")
                            .anyRequest().denyAll();
                })
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}
