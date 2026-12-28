package com.github.mariocalin.blablakar.app;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.EventHandler;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The design rules of the developer guide, in "Keep the layers apart", "One transaction for each use
 * case" and "Check who owns the data".
 */
class ArchitectureTest {

  private static final String ROOT = "com.github.mariocalin.blablakar";
  private static final String CORE = ROOT + ".core";
  private static final String APP = ROOT + ".app";

  private static final List<String> FEATURES = List.of("user", "vehicle", "trip", "notification");

  private static final JavaClasses CLASSES =
      new ClassFileImporter()
          .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
          .importPackages(ROOT);

  @Test
  void the_domain_does_not_use_spring_or_the_outer_layers() {
    noClasses()
        .that()
        .resideInAPackage("..domain..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage("org.springframework..", "..application..", APP + "..")
        .check(CLASSES);
  }

  @Test
  void the_application_does_not_use_spring_or_the_adapters() {
    noClasses()
        .that()
        .resideInAPackage("..application..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage(APP + "..", "org.springframework..", "jakarta.servlet..")
        .check(CLASSES);
  }

  @Test
  void input_adapters_do_not_use_repositories() {
    noClasses()
        .that()
        .resideInAPackage(APP + ".*.in..")
        .should()
        .dependOnClassesThat()
        .haveSimpleNameEndingWith("Repository")
        .because("controllers send commands and queries through the buses")
        .check(CLASSES);
  }

  @Test
  void input_adapters_do_not_use_output_adapters() {
    noClasses()
        .that()
        .resideInAPackage(APP + ".*.in..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(APP + ".*.out..")
        .check(CLASSES);
  }

  @Test
  void output_adapters_do_not_use_input_adapters() {
    noClasses()
        .that()
        .resideInAPackage(APP + ".*.out..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(APP + ".*.in..")
        .check(CLASSES);
  }

  @Test
  void adapters_are_input_or_output() {
    classes()
        .that()
        .resideInAPackage(APP + ".*..")
        .and()
        .resideOutsideOfPackages(APP + ".config..", APP + ".shared..", APP + ".email..")
        .should()
        .resideInAnyPackage(APP + ".*.in..", APP + ".*.out..")
        .check(CLASSES);
  }

  @Test
  void shared_code_does_not_use_the_features() {
    noClasses()
        .that()
        .resideInAnyPackage(
            CORE + ".shared..", CORE + ".arch..", APP + ".shared..", APP + ".email..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage(featurePackages(FEATURES))
        .check(CLASSES);
  }

  @ParameterizedTest
  @FieldSource("FEATURES")
  void a_feature_uses_only_the_ids_events_and_queries_of_another(final String feature) {
    noClasses()
        .that()
        .resideInAnyPackage(featurePackages(List.of(feature)))
        .should()
        .dependOnClassesThat(otherFeaturesExceptIdsEventsAndQueries(feature))
        .check(CLASSES);
  }

  @Test
  void event_handlers_only_send_commands() {
    fields()
        .that()
        .areDeclaredInClassesThat()
        .implement(EventHandler.class)
        .should()
        .haveRawType(CommandBus.class)
        .because("an event handler decides what to do, and a command does it")
        .check(CLASSES);
  }

  @Test
  void repositories_need_a_transaction_that_is_already_open() {
    classes()
        .that()
        .resideInAnyPackage(APP + ".*.out..", APP + ".email..")
        .and()
        .haveSimpleNameEndingWith("Repository")
        .should()
        .beAnnotatedWith(
            describe(
                "@Transactional(propagation = MANDATORY)",
                annotation ->
                    annotation.getRawType().isEquivalentTo(Transactional.class)
                        && annotation.as(Transactional.class).propagation()
                            == Propagation.MANDATORY))
        .because("the buses open the transaction of each use case")
        .check(CLASSES);
  }

  @Test
  void every_endpoint_is_under_the_api_prefix() {
    final List<String> pathsOutsideTheApi =
        CLASSES.stream()
            .filter(type -> type.isAnnotatedWith(RestController.class))
            .flatMap(controller -> pathsOf(controller.reflect()))
            .filter(path -> !path.startsWith("/api/"))
            .toList();

    assertThat(pathsOutsideTheApi)
        .as("WebSecurityConfig makes every GET outside /api/ public, for the SPA")
        .isEmpty();
  }

  /** The full paths of a controller, with the mappings of its endpoint interface. */
  private static Stream<String> pathsOf(final Class<?> controller) {
    final List<String> prefixes =
        pathsOf(AnnotatedElementUtils.findMergedAnnotation(controller, RequestMapping.class));

    return Arrays.stream(controller.getMethods())
        .map(method -> AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class))
        .filter(Objects::nonNull)
        .flatMap(mapping -> pathsOf(mapping).stream())
        .flatMap(path -> prefixes.stream().map(prefix -> prefix + path));
  }

  /** A mapping without a path, or no mapping at all, adds nothing to the path. */
  private static List<String> pathsOf(final @Nullable RequestMapping mapping) {
    if (mapping == null || mapping.path().length == 0) {
      return List.of("");
    }
    return List.of(mapping.path());
  }

  private static DescribedPredicate<JavaClass> otherFeaturesExceptIdsEventsAndQueries(
      final String feature) {
    final String[] otherFeatures =
        featurePackages(FEATURES.stream().filter(other -> !other.equals(feature)).toList());

    final DescribedPredicate<JavaClass> id =
        resideInAPackage("..domain").and(simpleNameEndingWith("Id"));
    final DescribedPredicate<JavaClass> event = resideInAPackage("..domain.event");
    // The queries and the types of their answers
    final DescribedPredicate<JavaClass> query =
        resideInAPackage("..application.query").and(not(simpleNameEndingWith("Handler")));

    return resideInAnyPackage(otherFeatures)
        .and(not(id.or(event).or(query)))
        .as("belong to another feature and are not its ids, events or queries");
  }

  /** A feature has its domain and use cases in blablakar-core, and its adapters in blablakar-app. */
  private static String[] featurePackages(final List<String> features) {
    return features.stream()
        .flatMap(feature -> Stream.of(CORE + "." + feature + "..", APP + "." + feature + ".."))
        .toArray(String[]::new);
  }
}
