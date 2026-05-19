package com.vlab.abastecimentos.web.rest;

import com.vlab.abastecimentos.service.AbastecimentoService;
import com.vlab.abastecimentos.service.dto.AbastecimentoDTO;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for querying motorista abastecimento history.
 */
@RestController
@RequestMapping("/api/v1/motoristas")
public class MotoristaResource {

    private static final Logger LOG = LoggerFactory.getLogger(MotoristaResource.class);

    private final AbastecimentoService abastecimentoService;

    public MotoristaResource(AbastecimentoService abastecimentoService) {
        this.abastecimentoService = abastecimentoService;
    }

    /**
     * {@code GET /motoristas/:cpf/historico} : get abastecimento history by motorista CPF.
     *
     * @param cpf the motorista CPF.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the history list in body.
     */
    @GetMapping("/{cpf}/historico")
    public ResponseEntity<List<AbastecimentoDTO>> getHistoricoByCpf(@PathVariable String cpf) {
        LOG.debug("REST request to get Abastecimento history by cpfMotorista : {}", cpf);

        List<AbastecimentoDTO> historico = abastecimentoService.findHistoricoByCpfMotorista(cpf);
        return ResponseEntity.ok().body(historico);
    }
}
