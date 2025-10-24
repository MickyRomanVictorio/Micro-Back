package com.galaxy.sgfc.service;

import com.galaxy.sgfc.domain.casos.Caso;
import com.galaxy.sgfc.domain.casos.EstadoCaso;
import com.galaxy.sgfc.repository.CasoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CasoService {

    private final CasoRepository casoRepository;

    public List<Caso> getBandejaDelFiscal(String fiscalId) {
        return casoRepository.findBandejaByFiscalId(fiscalId);
    }

    public Caso cambiarEstado(String casoId, EstadoCaso nuevoEstado) {
        Caso caso = casoRepository.findById(casoId)
                .orElseThrow(() -> new RuntimeException("Caso no encontrado"));

        // Aquí iría la lógica de validación del proceso
        // Ej: no puedes pasar de RECEPCIONADO a ACUSADO
        System.out.println("Cambiando estado del caso " + caso.getNuc() + " a " + nuevoEstado);

        caso.setEstado(nuevoEstado);
        return casoRepository.save(caso);
    }
}