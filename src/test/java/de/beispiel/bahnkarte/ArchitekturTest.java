package de.beispiel.bahnkarte;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

/** Macht die Architekturregeln aus docs/index.html ausführbar: Ein Verstoß bricht den Build. */
class ArchitekturTest {

    private final JavaClasses klassen = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("de.beispiel.bahnkarte");

    @Test
    void kernKenntKeineFrameworks() {
        noClasses().that().resideInAnyPackage("..domain..", "..application..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("org.springframework..", "jakarta..", "org.hibernate..")
                .check(klassen);
    }

    @Test
    void kernKenntKeineAdapter() {
        noClasses().that().resideInAnyPackage("..domain..", "..application..")
                .should().dependOnClassesThat().resideInAnyPackage("..adapter..", "..konfiguration..")
                .check(klassen);
    }

    @Test
    void domaeneKenntDieAnwendungsschichtNicht() {
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAPackage("..application..")
                .check(klassen);
    }

    @Test
    void moduleHabenKeineZyklen() {
        slices().matching("de.beispiel.bahnkarte.(*)..").should().beFreeOfCycles().check(klassen);
    }
}
