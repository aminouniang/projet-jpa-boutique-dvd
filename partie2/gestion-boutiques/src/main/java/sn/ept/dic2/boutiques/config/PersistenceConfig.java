package sn.ept.dic2.boutiques.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Clock;
import java.util.Optional;

@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "auditingDateTimeProvider")
public class PersistenceConfig {

    /** Horloge injectable : les règles métier (retards, tarifs) deviennent testables. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /** created_at / updated_at en Instant (UTC), cohérents avec l'horloge de l'application. */
    @Bean
    public DateTimeProvider auditingDateTimeProvider(Clock clock) {
        return () -> Optional.of(clock.instant());
    }
}
