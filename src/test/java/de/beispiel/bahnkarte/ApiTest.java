package de.beispiel.bahnkarte;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** Spielt den Weg von der Bestellung bis zur Kontrolle über HTTP und Datenbank durch. */
@SpringBootTest
class ApiTest {

    @Autowired
    private WebApplicationContext kontext;

    private MockMvc mvc;

    @BeforeEach
    void aufbauen() {
        mvc = MockMvcBuilders.webAppContextSetup(kontext).apply(springSecurity()).build();
    }

    @Test
    void bestellenVorzeigenSperren() throws Exception {
        String nummer = bestelle("tok_ok", 201, "$.kartennummer");

        mvc.perform(get("/api/karten/" + nummer).with(httpBasic("ben", "demo")))
                .andExpect(status().isNotFound());

        String antwort = mvc.perform(get("/api/karten/" + nummer + "/kontrollcode").with(httpBasic("anna", "demo")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String code = JsonPath.read(antwort, "$.code");

        kontrolliere(code, "GUELTIG");

        mvc.perform(post("/api/karten/" + nummer + "/sperrung").with(httpBasic("anna", "demo")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/karten/" + nummer + "/sperrung").with(httpBasic("service", "demo")))
                .andExpect(status().isOk());

        kontrolliere(code, "GESPERRT");
        mvc.perform(get("/api/kontrolle/offline-paket").with(httpBasic("zugpersonal", "demo")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sperrliste[0]").value(nummer));
    }

    @Test
    void abgelehnteZahlungUndAusfall() throws Exception {
        bestelle("tok_abgelehnt", 402, "$.status");
        bestelle("tok_timeout", 503, "$.detail");
    }

    @Test
    void ohneAnmeldungKeinZugriff() throws Exception {
        mvc.perform(get("/api/kontrolle/offline-paket")).andExpect(status().isUnauthorized());
    }

    @Test
    void startseiteIstOffenAllesAndereBleibtGesperrt() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/index.html")).andExpect(status().isOk());
        mvc.perform(get("/unbekannt").with(httpBasic("anna", "demo"))).andExpect(status().isForbidden());
    }

    @Test
    void anmeldungNenntRolleUndPrueftPasswort() throws Exception {
        mvc.perform(get("/api/ich").with(httpBasic("service", "demo")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("service"))
                .andExpect(jsonPath("$.rollen.length()").value(1))
                .andExpect(jsonPath("$.rollen[0]").value("SERVICE"));
        mvc.perform(get("/api/ich").with(httpBasic("service", "falsch"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/ich")).andExpect(status().isUnauthorized());
    }

    private String bestelle(String token, int erwartet, String feld) throws Exception {
        String anfrage = """
                {"inhaber":"Anna Müller","email":"anna@example.org","typ":"BASIS_25",
                 "gueltigAb":"%s","zahlungstoken":"%s"}
                """.formatted(LocalDate.now(ZoneId.of("Europe/Berlin")), token);
        String antwort = mvc.perform(post("/api/karten").with(httpBasic("anna", "demo"))
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON).content(anfrage))
                .andExpect(status().is(erwartet)).andReturn().getResponse().getContentAsString();
        return JsonPath.read(antwort, feld);
    }

    private void kontrolliere(String code, String urteil) throws Exception {
        mvc.perform(post("/api/kontrolle").with(httpBasic("zugpersonal", "demo"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"" + code + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.urteil").value(urteil));
    }
}
