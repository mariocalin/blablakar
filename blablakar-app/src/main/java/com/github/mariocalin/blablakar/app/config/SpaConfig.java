package com.github.mariocalin.blablakar.app.config;

import java.io.IOException;
import java.time.Duration;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Serves the SPA of {@code blablakar-web}, whose build is in {@code META-INF/resources} of its jar.
 * It replaces the static resources of Spring Boot, which {@code spring.web.resources.add-mappings}
 * turns off.
 *
 * <p>A path that is not a file, such as {@code /trips/1}, is a route of Angular, so it gets {@code
 * index.html}. This makes the page load when the user reloads it or opens a link. The controllers
 * go first, so a path of the API never gets here when it exists.
 *
 * <p>The browser keeps the files with a hash in their name, such as {@code main-XQ6V23NP.js}. Spring
 * Security tells it not to keep the others, so it always gets the {@code index.html} of the last
 * version, which has the names of the new files.
 */
@Configuration
public class SpaConfig implements WebMvcConfigurer {

  private static final String SPA_LOCATION = "classpath:/META-INF/resources/";
  private static final String INDEX = "index.html";

  /** The build adds a hash of the content to the name, so a file with this name never changes. */
  private static final String FILE_WITH_HASH = "/{file:.+-[\\w-]{8}\\.(?:js|css)}";

  private static final CacheControl KEEP_FOR_A_YEAR =
      CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable();

  /** The resource handler ignores an empty path, so the root needs its own forward. */
  @Override
  public void addViewControllers(final ViewControllerRegistry registry) {
    registry.addViewController("/").setViewName("forward:/" + INDEX);
  }

  @Override
  public void addResourceHandlers(final ResourceHandlerRegistry registry) {
    registry
        .addResourceHandler(FILE_WITH_HASH)
        .addResourceLocations(SPA_LOCATION)
        .setCacheControl(KEEP_FOR_A_YEAR);
    registry
        .addResourceHandler("/**")
        .addResourceLocations(SPA_LOCATION)
        .resourceChain(true)
        .addResolver(new SpaResourceResolver());
  }

  /** The file of the path if it exists, {@code index.html} for a route, and nothing otherwise. */
  private static final class SpaResourceResolver extends PathResourceResolver {

    @Override
    protected @Nullable Resource getResource(final String resourcePath, final Resource location)
        throws IOException {
      final Resource file = super.getResource(resourcePath, location);
      if (file != null) {
        return file;
      }
      if (isRouteOfTheSpa(resourcePath)) {
        return super.getResource(INDEX, location);
      }
      return null;
    }

    /**
     * A path of the API that does not exist must get a 404, not the page. So must a missing file,
     * such as {@code logo.svg}: a route of Angular has no dot in its last segment.
     */
    private static boolean isRouteOfTheSpa(final String resourcePath) {
      final boolean isApi = resourcePath.equals("api") || resourcePath.startsWith("api/");
      final String lastSegment = resourcePath.substring(resourcePath.lastIndexOf('/') + 1);
      return !isApi && !lastSegment.contains(".");
    }
  }
}
