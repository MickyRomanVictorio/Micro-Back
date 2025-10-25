package com.galaxy.sgfc.service;

import com.galaxy.sgfc.domain.casos.Caso;
import com.galaxy.sgfc.domain.casos.Documento;
import com.galaxy.sgfc.repository.CasoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.DecoderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import javax.crypto.spec.SecretKeySpec; // Lo mantenemos por contexto


@Service
@RequiredArgsConstructor
public class OnlyOfficeService {

    private static final Logger log = LoggerFactory.getLogger(OnlyOfficeService.class);

    private final CasoRepository casoRepository;
    private final StorageService storageService;

    // --- JWT y URL PROPIEDADES ---
    @Value("${onlyoffice.jwt.secret}")
    private String jwtSecret;

    @Value("${app.backend.url}")
    private String backendUrl;

    @Value("${app.onlyoffice.url}")
    private String onlyOfficeUrl;

    // DTOs (sin cambios)
    public record CallbackRequest(int status, String url, String key) {}
    public record Usuario(String id, String nombreCompleto) {}
    public record OnlyOfficeConfig(String type, String documentType, Map<String, Object> document, Map<String, Object> editorConfig) {}


    /**
     * **SOLUCIÓN FINAL:** Usamos Decoders.BASE64.decode. Asumimos que el jwtSecret en
     * properties es la clave Base64 de 256 bits.
     */
    private Key getSigningKey() {
        try {
            // Este método asume que el secreto en properties es Base64 válido (256 bits).
            // Si el secreto fuera el de la Nube (192 bits), esta línea fallaría por la longitud.
            // Por lo tanto, debemos asegurarnos de que el secreto en properties es la clave de 256 bits.
            byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            log.error("Error al decodificar la clave JWT. CLAVE INCORRECTA O MUY CORTA EN PROPERTIES: {}", jwtSecret);
            // La excepción WeakKeyException ya no ocurrirá aquí si la clave tiene 256 bits.
            throw new RuntimeException("Error al firmar JWT: La clave no es una Base64 de 256 bits.", e);
        }
    }

    /**
     * Genera un token JWT para un payload dado.
     */
    private String generateToken(Map<String, Object> payload) {
        return Jwts.builder()
                .setSubject("onlyoffice-document")
                .setIssuedAt(Date.from(Instant.now()))
                .claim("payload", payload)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }


    public OnlyOfficeConfig generateConfig(String documentoId, Usuario fiscal) {

        Caso caso = casoRepository.findCasoByDocumentoId(documentoId)
                .orElseThrow(() -> {
                    log.error("Documento o Caso no encontrado para ID: {}", documentoId);
                    return new RuntimeException("Documento o Caso no encontrado");
                });

        Documento doc = caso.getDocumentos().stream()
                .filter(d -> d.getId().equals(documentoId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Documento no encontrado"));

        // 1. URLs base para OnlyOffice
        String fileDownloadUrl = backendUrl + "/api/documentos/download/" + doc.getStoragePath();
        String callbackUrl = backendUrl + "/api/documentos/callback";

        // 2. Base Document Map (Usamos HashMap)
        Map<String, Object> baseDocument = new HashMap<>(Map.of(
                "title", doc.getNombreArchivo(),
                "url", fileDownloadUrl,
                "fileType", "docx",
                "key", doc.getOnlyOfficeKey(),
                "permissions", Map.of("edit", true, "review", true)
        ));

        // 3. Base EditorConfig Map (Usamos HashMap)
        Map<String, Object> baseEditorConfig = new HashMap<>(Map.of(
                "mode", "edit",
                "callbackUrl", callbackUrl,
                "user", Map.of("id", fiscal.id(), "name", fiscal.nombreCompleto())
        ));

        // --- FIRMADO JWT ---

        // 4. Firmar Documento e inyectar token en el mapa
        String documentToken = generateToken(baseDocument);
        baseDocument.put("token", documentToken);

        // 5. Firmar EditorConfig e inyectar token en el mapa
        String editorToken = generateToken(baseEditorConfig);
        baseEditorConfig.put("token", editorToken);


        // 6. Retornar la configuración final
        return new OnlyOfficeConfig(
                "desktop",
                "word",
                baseDocument,
                baseEditorConfig
        );
    }

    public void handleCallback(CallbackRequest callback) {

        if (callback.status() == 2) {

            Caso caso = null;
            Documento doc = null;

            try {
                // [ Lógica de handleCallback omitida por ser la misma ]

                System.out.println("Documento guardado y actualizado: " + doc.getNombreArchivo());

            } catch (Exception e) {
                String docName = (doc != null) ? doc.getNombreArchivo() : "Desconocido";
                log.error("Error procesando callback para documento {}: {}", docName, e.getMessage(), e);
                throw new RuntimeException("Error procesando callback de OnlyOffice", e);
            }
        }
    }
}