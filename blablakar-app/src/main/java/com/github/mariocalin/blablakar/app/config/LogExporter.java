package com.github.mariocalin.blablakar.app.config;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import com.github.mariocalin.blablakar.app.shared.web.RequestIdFilter;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Sends the log with OpenTelemetry, besides writing it to the console. Each line has the ids of its
 * request and of its trace. The lines before this bean, from the start of the application, are only
 * in the console.
 */
@Component
@ConditionalOnProperty("management.opentelemetry.logging.export.otlp.endpoint")
public class LogExporter implements InitializingBean, DisposableBean {

  private final OpenTelemetryAppender appender = new OpenTelemetryAppender();

  public LogExporter(final OpenTelemetry openTelemetry) {
    appender.setName("OPEN_TELEMETRY");
    appender.setMdcAttributesIncluded(RequestIdFilter.REQUEST_ID);
    appender.setOpenTelemetry(openTelemetry);
  }

  @Override
  public void afterPropertiesSet() {
    final Logger root = rootLogger();
    appender.setContext(root.getLoggerContext());
    appender.start();
    root.addAppender(appender);
  }

  @Override
  public void destroy() {
    rootLogger().detachAppender(appender);
    appender.stop();
  }

  private static Logger rootLogger() {
    return ((LoggerContext) LoggerFactory.getILoggerFactory()).getLogger(Logger.ROOT_LOGGER_NAME);
  }
}
