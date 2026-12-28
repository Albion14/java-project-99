package hexlet.code.component;

import io.sentry.Sentry;
import io.sentry.protocol.SentryId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("prod")
@ConditionalOnProperty(name = "SENTRY_TEST_EVENT", havingValue = "true")
public class SentryTestEvent implements CommandLineRunner {
  @Override
  public void run(String... args) {
    if (!Sentry.isEnabled()) {
      log.warn("Sentry test event skipped because Sentry is disabled");
      return;
    }
    SentryId eventId =
        Sentry.captureException(new IllegalStateException("Task Manager Sentry test"));
    log.info("Sentry test event captured with id {}", eventId);
  }
}
