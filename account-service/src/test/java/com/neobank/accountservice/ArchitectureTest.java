package com.neobank.accountservice;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

//Automatically scans all compiled classes in com.neobank.accountservice during 'mvn test'
@AnalyzeClasses(packages = "com.neobank.accountservice")
public class ArchitectureTest {

    // Enforces Clean Architecture rule: Services must NEVER depend on Spring HTTP (ResponseEntity, HttpStatus...)
    @ArchTest
    public static final ArchRule servicesMustNotDependOnSpringHttp =
            noClasses().that().resideInAPackage("..service..")
                    .should().dependOnClassesThat().resideInAnyPackage("..http..","..controller..");

    // Enforces layered architecture: Controllers must talk to Services, NEVER directly to Repositories
    @ArchTest
    static final ArchRule controllersShouldNotDependOnRepositories =
            noClasses().that().resideInAPackage("..controller..")
                    .should().dependOnClassesThat().resideInAPackage("..repository..");
}
