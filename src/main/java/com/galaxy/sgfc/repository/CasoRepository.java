package com.galaxy.sgfc.repository;

import com.galaxy.sgfc.domain.casos.Caso;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import java.util.List;
import java.util.Optional;

public interface CasoRepository extends MongoRepository<Caso, String> {

    // --- Esta es la consulta clave para la "Bandeja de Tareas" ---
    @Query("{ 'fiscalAsignadoId': ?0, 'estado': { $in: ['RECEPCIONADO', 'REQUIERE_ACUSACION'] } }")
    List<Caso> findBandejaByFiscalId(String fiscalId);

    // Query para encontrar el caso que contiene un documento específico
    @Query("{ 'documentos.id': ?0 }")
    Optional<Caso> findCasoByDocumentoId(String documentoId);
}