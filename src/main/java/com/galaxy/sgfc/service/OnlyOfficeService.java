package com.galaxy.sgfc.service;

import com.galaxy.sgfc.domain.casos.Caso;
import com.galaxy.sgfc.domain.casos.Documento;
import com.galaxy.sgfc.repository.CasoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URL;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OnlyOfficeService {

    private final CasoRepository casoRepository;
    private final StorageService storageService;

    @Value("${app.backend.url}")
    private String backendUrl; // http://sgfc-api:8080

    @Value("${app.onlyoffice.url}")
    private String onlyOfficeUrl; // http://onlyoffice-docs

    // DTOs internos para el callback
    public record CallbackRequest(int status, String url, String key) {}

    // DTOs internos para la configuración (Helper DTO)
    public record Usuario(String id, String nombreCompleto) {}

    // DTOs internos para la configuración (Respuesta)
    public record OnlyOfficeConfig(String type, String documentType, Map<String, Object> document, Map<String, Object> editorConfig) {}


    public OnlyOfficeConfig generateConfig(String documentoId, Usuario fiscal) {

        Caso caso = casoRepository.findCasoByDocumentoId(documentoId)
                .orElseThrow(() -> new RuntimeException("Documento o Caso no encontrado"));

        Documento doc = caso.getDocumentos().stream()
                .filter(d -> d.getId().equals(documentoId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        // 1. URLs que OnlyOffice usará para comunicarse con NOSOTROS (el backend Java)
        String fileDownloadUrl = backendUrl + "/api/documentos/download/" + doc.getStoragePath();
        String callbackUrl = backendUrl + "/api/documentos/callback";

        // 2. Configuración del Documento
        Map<String, Object> document = Map.of(
                "title", doc.getNombreArchivo(),
                "url", fileDownloadUrl,
                "fileType", "docx",
                "key", doc.getOnlyOfficeKey(),
                "permissions", Map.of("edit", true, "review", true)
        );

        // --- INICIO DE LA CORRECCIÓN ---

        // 3. Configuración del Editor (quién está editando)
        Map<String, Object> editorConfig = Map.of(
//                "user", Map.of("id", fiscal.id(), "name", fiscal.nombreCompleto()),
                "mode", "edit", // "view" para solo lectura
                "callbackUrl", callbackUrl
        );

        // --- FIN DE LA CORRECCIÓN ---

        // 4. Configuración General (URL del servidor OnlyOffice)
        return new OnlyOfficeConfig(
                "desktop",  // type
                "word",     // documentType (porque es un docx)
                document,
                editorConfig
        );
    }

    public void handleCallback(CallbackRequest callback) {
        // Status 2 = "Documento listo para guardar"
        if (callback.status() == 2) {
            try {
                // 1. Descargar el archivo actualizado desde la URL temporal de OnlyOffice
                URL url = new URL(callback.url());
                InputStream inputStream = url.openStream();

                // 2. Encontrar el documento en nuestra BBDD usando la KEY
                String docKey = callback.key();
                Caso caso = casoRepository.findAll().stream()
                        .filter(c -> c.getDocumentos().stream().anyMatch(d -> d.getOnlyOfficeKey().equals(docKey)))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Caso no encontrado para la key: " + docKey));

                Documento doc = caso.getDocumentos().stream()
                        .filter(d -> d.getOnlyOfficeKey().equals(docKey))
                        .findFirst().get();

                // 3. Guardar el archivo en nuestro storage
                storageService.save(inputStream, doc.getStoragePath());
                inputStream.close();

                // 4. (¡IMPORTANTE!) Regenerar la key para la próxima sesión de edición
                doc.setOnlyOfficeKey(UUID.randomUUID().toString());
                casoRepository.save(caso);

                System.out.println("Documento guardado y actualizado: " + doc.getNombreArchivo());

            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Error procesando callback de OnlyOffice", e);
            }
        }
    }
}