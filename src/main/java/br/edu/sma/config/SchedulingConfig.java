package br.edu.sma.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.sma.service.scheduling.FirstAvailableSlotFinder;
import br.edu.sma.service.scheduling.ISlotFinder;

@Configuration
public class SchedulingConfig {

    @Bean
    ISlotFinder slotFinder(SmaProperties properties) {
        return new FirstAvailableSlotFinder(properties.zoneId(), Duration.ofMinutes(60), 10);
    }
}
