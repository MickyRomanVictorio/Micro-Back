package com.galaxy.sgfc.web;

import com.galaxy.sgfc.repository.UsuarioRepository;
import com.galaxy.sgfc.service.OnlyOfficeService;
import com.galaxy.sgfc.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/documentos")
@RequiredArgsConstructor
public class DocumentoController {

    private final OnlyOfficeService onlyOfficeService;
    private final StorageService storageService;
    private final UsuarioRepository usuarioRepository; // Para obtener el usuario actual
    private static final Logger log = LoggerFactory.getLogger(DocumentoController.class);

    // Endpoint para el MFE de OnlyOffice
    @GetMapping("/{documentoId}/config")
    public ResponseEntity<OnlyOfficeService.OnlyOfficeConfig> getOnlyOfficeConfig(@PathVariable String documentoId) {
        log.info(">>> Petición GET /config recibida para docId: {}", documentoId);
        // Obtener el usuario fiscal logueado
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        com.galaxy.sgfc.domain.usuarios.Usuario usuario = usuarioRepository.findByUsername(username).get();

        // Convertir a DTO simple para el servicio
        OnlyOfficeService.Usuario fiscal = new OnlyOfficeService.Usuario(usuario.getId(), usuario.getNombreCompleto());

        OnlyOfficeService.OnlyOfficeConfig config = onlyOfficeService.generateConfig(documentoId, fiscal);
        return ResponseEntity.ok(config);
    }

    // Endpoint para el CALLBACK (lo llama el servidor de OnlyOffice)
    @PostMapping("/callback")
    public ResponseEntity<Map<String, Integer>> onlyOfficeCallback(@RequestBody OnlyOfficeService.CallbackRequest callback) {
        // --- AÑADE LOG AQUÍ TAMBIÉN ---
        log.info(">>> Petición POST /callback recibida: status={}, key={}", callback.status(), callback.key());
        try {
            onlyOfficeService.handleCallback(callback);
            return ResponseEntity.ok(Map.of("error", 0));
        } catch (Exception e) {
            log.error("!!! Callback: EXCEPCIÓN en DocumentoController: {}", e.getMessage());
            // e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", 1));
        }
    }

    // Endpoint para DESCARGA (lo llama el servidor de OnlyOffice)
    @GetMapping("/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {
        // --- REEMPLAZA System.out POR log.info/log.error ---
        log.info(">>> Petición GET /download recibida para: {}", filename);
        try {
            log.info(">>> Download: Llamando a storageService.load...");
            Resource resource = storageService.load(filename);
            log.info(">>> Download: Archivo cargado por storageService: {}", resource.getFilename());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (Exception e) {
            log.error("!!! Download: EXCEPCIÓN en DocumentoController para {}: {}", filename, e.getMessage());
            // e.printStackTrace(); // Puedes mantener esto si quieres el stack trace completo
            return ResponseEntity.notFound().build();
        }
    }
}