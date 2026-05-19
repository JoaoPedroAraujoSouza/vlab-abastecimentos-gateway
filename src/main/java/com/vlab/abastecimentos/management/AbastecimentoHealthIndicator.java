package com.vlab.abastecimentos.management;

import com.vlab.abastecimentos.repository.AbastecimentoRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom health indicator for the Abastecimento domain.
 */
@Component("abastecimento")
public class AbastecimentoHealthIndicator implements HealthIndicator {

    private final AbastecimentoRepository abastecimentoRepository;

    public AbastecimentoHealthIndicator(AbastecimentoRepository abastecimentoRepository) {
        this.abastecimentoRepository = abastecimentoRepository;
    }

    @Override
    public Health health() {
        try {
            long count = abastecimentoRepository.count();

            return Health.up().withDetail("table", "abastecimento").withDetail("records", count).build();
        } catch (Exception exception) {
            return Health.down(exception).withDetail("table", "abastecimento").build();
        }
    }
}
