package com.vlab.abastecimentos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vlab.abastecimentos.domain.Abastecimento;
import com.vlab.abastecimentos.domain.enumeration.TipoCombustivel;
import com.vlab.abastecimentos.repository.AbastecimentoRepository;
import com.vlab.abastecimentos.service.dto.AbastecimentoDTO;
import com.vlab.abastecimentos.service.mapper.AbastecimentoMapper;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbastecimentoServiceTest {

    @Mock
    private AbastecimentoRepository abastecimentoRepository;

    @Mock
    private AbastecimentoMapper abastecimentoMapper;

    private AbastecimentoService abastecimentoService;

    @BeforeEach
    void setUp() {
        abastecimentoService = new AbastecimentoService(abastecimentoRepository, abastecimentoMapper);
    }

    @Test
    void saveShouldMarkImproperDataWhenGasolinaPriceIsTwentyFivePercentAboveAverage() {
        AbastecimentoDTO dto = createAbastecimentoDTO(TipoCombustivel.GASOLINA, "8.00");
        Abastecimento entity = createAbastecimento(TipoCombustivel.GASOLINA, "8.00");

        when(abastecimentoMapper.toEntity(dto)).thenReturn(entity);
        when(abastecimentoRepository.save(any(Abastecimento.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(abastecimentoMapper.toDto(any(Abastecimento.class))).thenAnswer(invocation -> toDto(invocation.getArgument(0)));

        AbastecimentoDTO result = abastecimentoService.save(dto);

        assertThat(result.getImproperData()).isTrue();

        ArgumentCaptor<Abastecimento> captor = ArgumentCaptor.forClass(Abastecimento.class);
        verify(abastecimentoRepository).save(captor.capture());
        assertThat(captor.getValue().getImproperData()).isTrue();
    }

    @Test
    void saveShouldNotMarkImproperDataWhenGasolinaPriceIsBelowThreshold() {
        AbastecimentoDTO dto = createAbastecimentoDTO(TipoCombustivel.GASOLINA, "6.20");
        Abastecimento entity = createAbastecimento(TipoCombustivel.GASOLINA, "6.20");

        when(abastecimentoMapper.toEntity(dto)).thenReturn(entity);
        when(abastecimentoRepository.save(any(Abastecimento.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(abastecimentoMapper.toDto(any(Abastecimento.class))).thenAnswer(invocation -> toDto(invocation.getArgument(0)));

        AbastecimentoDTO result = abastecimentoService.save(dto);

        assertThat(result.getImproperData()).isFalse();

        ArgumentCaptor<Abastecimento> captor = ArgumentCaptor.forClass(Abastecimento.class);
        verify(abastecimentoRepository).save(captor.capture());
        assertThat(captor.getValue().getImproperData()).isFalse();
    }

    private AbastecimentoDTO createAbastecimentoDTO(TipoCombustivel tipoCombustivel, String precoPorLitro) {
        AbastecimentoDTO dto = new AbastecimentoDTO();
        dto.setIdPosto(1L);
        dto.setDataHora(Instant.parse("2026-05-18T12:00:00Z"));
        dto.setTipoCombustivel(tipoCombustivel);
        dto.setPrecoPorLitro(new BigDecimal(precoPorLitro));
        dto.setVolumeAbastecido(new BigDecimal("40.50"));
        dto.setCpfMotorista("52998224725");
        return dto;
    }

    private Abastecimento createAbastecimento(TipoCombustivel tipoCombustivel, String precoPorLitro) {
        Abastecimento abastecimento = new Abastecimento();
        abastecimento.setIdPosto(1L);
        abastecimento.setDataHora(Instant.parse("2026-05-18T12:00:00Z"));
        abastecimento.setTipoCombustivel(tipoCombustivel);
        abastecimento.setPrecoPorLitro(new BigDecimal(precoPorLitro));
        abastecimento.setVolumeAbastecido(new BigDecimal("40.50"));
        abastecimento.setCpfMotorista("52998224725");
        return abastecimento;
    }

    private AbastecimentoDTO toDto(Abastecimento abastecimento) {
        AbastecimentoDTO dto = new AbastecimentoDTO();
        dto.setId(abastecimento.getId());
        dto.setIdPosto(abastecimento.getIdPosto());
        dto.setDataHora(abastecimento.getDataHora());
        dto.setTipoCombustivel(abastecimento.getTipoCombustivel());
        dto.setPrecoPorLitro(abastecimento.getPrecoPorLitro());
        dto.setVolumeAbastecido(abastecimento.getVolumeAbastecido());
        dto.setCpfMotorista(abastecimento.getCpfMotorista());
        dto.setImproperData(abastecimento.getImproperData());
        return dto;
    }
}
