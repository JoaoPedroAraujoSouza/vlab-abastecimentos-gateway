package com.vlab.abastecimentos.service.mapper;

import com.vlab.abastecimentos.domain.Abastecimento;
import com.vlab.abastecimentos.service.dto.AbastecimentoDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Abastecimento} and its DTO {@link AbastecimentoDTO}.
 */
@Mapper(componentModel = "spring")
public interface AbastecimentoMapper extends EntityMapper<AbastecimentoDTO, Abastecimento> {}
