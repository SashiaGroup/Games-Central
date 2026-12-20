package ir.sashia.games.central.shared.internal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;
import java.util.TimeZone;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(TimeConfig.TimeProperties.class)
class TimeConfig {

    @ConfigurationProperties("central.time")
    record TimeProperties(ZoneId zone) {}

    TimeConfig(TimeProperties time) {
        // Hibernate generates LocalDateTime creation timestamps in the JVM default zone.
        TimeZone.setDefault(TimeZone.getTimeZone(time.zone()));
    }

    @Bean
    Clock applicationClock(TimeProperties time) {
        return Clock.system(time.zone());
    }
}
