package com.galaxy.sgfc.web;

import com.galaxy.sgfc.domain.casos.Caso;
import com.galaxy.sgfc.domain.casos.EstadoCaso;
import com.galaxy.sgfc.service.CasoService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/casos")
@RequiredArgsConstructor
public class CasoController {

    private final CasoService casoService;

    // Endpoint para la BANDEJA DE TAREAS (consumido por mfe-casos)
    @GetMapping("/bandeja/{fiscalId}")
    public ResponseEntity<List<Caso>> getBandejaDelFiscal(@PathVariable String fiscalId) {
        List<Caso> bandeja = casoService.getBandejaDelFiscal(fiscalId);
        return ResponseEntity.ok(bandeja);
    }

    @Data
    static class EstadoChangeRequest {
        private EstadoCaso nuevoEstado;
    }

    // Endpoint para el PROCESO (cambiar estado)
    @PostMapping("/{casoId}/cambiar-estado")
    public ResponseEntity<Caso> cambiarEstado(@PathVariable String casoId, @RequestBody EstadoChangeRequest request) {
        Caso casoActualizado = casoService.cambiarEstado(casoId, request.getNuevoEstado());
        return ResponseEntity.ok(casoActualizado);
    }
}