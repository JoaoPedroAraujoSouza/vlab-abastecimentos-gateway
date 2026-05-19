package com.vlab.abastecimentos.service;

import com.vlab.abastecimentos.domain.Abastecimento;
import com.vlab.abastecimentos.domain.enumeration.TipoCombustivel;
import com.vlab.abastecimentos.repository.AbastecimentoRepository;
import com.vlab.abastecimentos.service.dto.AbastecimentoDTO;
import com.vlab.abastecimentos.service.mapper.AbastecimentoMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.vlab.abastecimentos.domain.Abastecimento}.
 */
@Service
@Transactional
public class AbastecimentoService {

    private static final Logger LOG = LoggerFactory.getLogger(AbastecimentoService.class);

    private static final BigDecimal ANOMALY_THRESHOLD_MULTIPLIER = new BigDecimal("1.25");
    private static final BigDecimal GASOLINA_AVERAGE_PRICE = new BigDecimal("6.00");
    private static final BigDecimal ETANOL_AVERAGE_PRICE = new BigDecimal("4.20");
    private static final BigDecimal DIESEL_AVERAGE_PRICE = new BigDecimal("6.50");

    private final AbastecimentoRepository abastecimentoRepository;

    private final AbastecimentoMapper abastecimentoMapper;

    public AbastecimentoService(AbastecimentoRepository abastecimentoRepository, AbastecimentoMapper abastecimentoMapper) {
        this.abastecimentoRepository = abastecimentoRepository;
        this.abastecimentoMapper = abastecimentoMapper;
    }

    /**
     * Save a abastecimento.
     *
     * @param abastecimentoDTO the entity to save.
     * @return the persisted entity.
     */
    public AbastecimentoDTO save(AbastecimentoDTO abastecimentoDTO) {
        LOG.debug("Request to save Abastecimento : {}", abastecimentoDTO);
        Abastecimento abastecimento = abastecimentoMapper.toEntity(abastecimentoDTO);
        applyImproperDataRule(abastecimento);
        abastecimento = abastecimentoRepository.save(abastecimento);
        return abastecimentoMapper.toDto(abastecimento);
    }

    /**
     * Update a abastecimento.
     *
     * @param abastecimentoDTO the entity to save.
     * @return the persisted entity.
     */
    public AbastecimentoDTO update(AbastecimentoDTO abastecimentoDTO) {
        LOG.debug("Request to update Abastecimento : {}", abastecimentoDTO);
        Abastecimento abastecimento = abastecimentoMapper.toEntity(abastecimentoDTO);
        applyImproperDataRule(abastecimento);
        abastecimento = abastecimentoRepository.save(abastecimento);
        return abastecimentoMapper.toDto(abastecimento);
    }

    /**
     * Partially update a abastecimento.
     *
     * @param abastecimentoDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AbastecimentoDTO> partialUpdate(AbastecimentoDTO abastecimentoDTO) {
        LOG.debug("Request to partially update Abastecimento : {}", abastecimentoDTO);

        return abastecimentoRepository
            .findById(abastecimentoDTO.getId())
            .map(existingAbastecimento -> {
                abastecimentoMapper.partialUpdate(existingAbastecimento, abastecimentoDTO);
                applyImproperDataRule(existingAbastecimento);

                return existingAbastecimento;
            })
            .map(abastecimentoRepository::save)
            .map(abastecimentoMapper::toDto);
    }

    private void applyImproperDataRule(Abastecimento abastecimento) {
        BigDecimal referenceAverage = getReferenceAverage(abastecimento.getTipoCombustivel());
        BigDecimal anomalyThreshold = referenceAverage.multiply(ANOMALY_THRESHOLD_MULTIPLIER);

        boolean improperData = abastecimento.getPrecoPorLitro().compareTo(anomalyThreshold) >= 0;
        abastecimento.setImproperData(improperData);
    }

    private BigDecimal getReferenceAverage(TipoCombustivel tipoCombustivel) {
        return switch (tipoCombustivel) {
            case GASOLINA -> GASOLINA_AVERAGE_PRICE;
            case ETANOL -> ETANOL_AVERAGE_PRICE;
            case DIESEL -> DIESEL_AVERAGE_PRICE;
        };
    }

    @Transactional(readOnly = true)
    public List<AbastecimentoDTO> findHistoricoByCpfMotorista(String cpfMotorista) {
        LOG.debug("Request to get Abastecimento history by cpfMotorista : {}", cpfMotorista);
        return abastecimentoMapper.toDto(abastecimentoRepository.findByCpfMotoristaOrderByDataHoraDesc(cpfMotorista));
    }

    /**
     * Get one abastecimento by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AbastecimentoDTO> findOne(Long id) {
        LOG.debug("Request to get Abastecimento : {}", id);
        return abastecimentoRepository.findById(id).map(abastecimentoMapper::toDto);
    }

    /**
     * Delete the abastecimento by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Abastecimento : {}", id);
        abastecimentoRepository.deleteById(id);
    }
}
