package com.galaxy.sgfc.domain.casos;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Data
@Document(collection = "casos")
public class Caso {
    @Id
    private String id;
    private String nuc; // Número Único de Caso
    private String titulo;
    private String fiscalAsignadoId; // ID del Usuario
    private EstadoCaso estado;
    private List<Documento> documentos;
}