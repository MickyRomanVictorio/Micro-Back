package com.galaxy.sgfc.domain.casos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Documento {
    private String id; // UUID
    private String nombreArchivo; // "Atestado Policial.docx"

    // Clave para OnlyOffice, se regenera con cada guardado
    private String onlyOfficeKey;

    // Ubicación simulada en nuestro storage
    private String storagePath;
}