package com.vlab.abastecimentos.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.vlab.abastecimentos.domain.enumeration.TipoCombustivel;
import com.vlab.abastecimentos.web.rest.TestUtil;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AbastecimentoDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(AbastecimentoDTO.class);
        AbastecimentoDTO abastecimentoDTO1 = new AbastecimentoDTO();
        abastecimentoDTO1.setId(1L);
        AbastecimentoDTO abastecimentoDTO2 = new AbastecimentoDTO();
        assertThat(abastecimentoDTO1).isNotEqualTo(abastecimentoDTO2);
        abastecimentoDTO2.setId(abastecimentoDTO1.getId());
        assertThat(abastecimentoDTO1).isEqualTo(abastecimentoDTO2);
        abastecimentoDTO2.setId(2L);
        assertThat(abastecimentoDTO1).isNotEqualTo(abastecimentoDTO2);
        abastecimentoDTO1.setId(null);
        assertThat(abastecimentoDTO1).isNotEqualTo(abastecimentoDTO2);
    }

    @Test
    void shouldRejectInvalidCpfMotorista() {
        AbastecimentoDTO dto = createValidAbastecimentoDTO();
        dto.setCpfMotorista("12345678900");

        Set<ConstraintViolation<AbastecimentoDTO>> violations = validate(dto);

        assertThat(violations).anySatisfy(violation -> {
            assertThat(violation.getPropertyPath().toString()).isEqualTo("cpfMotorista");
            assertThat(violation.getMessage()).contains("CPF");
        });
    }

    private Set<ConstraintViolation<AbastecimentoDTO>> validate(AbastecimentoDTO dto) {
        try (ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = validatorFactory.getValidator();
            return validator.validate(dto);
        }
    }

    private AbastecimentoDTO createValidAbastecimentoDTO() {
        AbastecimentoDTO dto = new AbastecimentoDTO();
        dto.setIdPosto(1L);
        dto.setDataHora(Instant.now());
        dto.setTipoCombustivel(TipoCombustivel.GASOLINA);
        dto.setPrecoPorLitro(new BigDecimal("6.20"));
        dto.setVolumeAbastecido(new BigDecimal("40.50"));
        dto.setCpfMotorista("52998224725");
        return dto;
    }
}
