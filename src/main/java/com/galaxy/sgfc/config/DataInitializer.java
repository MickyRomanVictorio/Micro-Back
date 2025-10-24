package com.galaxy.sgfc.config;

import com.galaxy.sgfc.domain.casos.Caso;
import com.galaxy.sgfc.domain.casos.Documento;
import com.galaxy.sgfc.domain.casos.EstadoCaso;
import com.galaxy.sgfc.domain.usuarios.Usuario;
import com.galaxy.sgfc.repository.CasoRepository;
import com.galaxy.sgfc.repository.UsuarioRepository;
import com.galaxy.sgfc.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CasoRepository casoRepository;
    private final PasswordEncoder passwordEncoder;
    private final StorageService storageService;

    @Override
    public void run(String... args) throws Exception {
        // Limpiar BBDD al iniciar (para demos)
        usuarioRepository.deleteAll();
        casoRepository.deleteAll();

        // --- 1. Crear usuario Fiscal ---
        Usuario fiscalPerez = new Usuario();
        fiscalPerez.setUsername("fperez");
        fiscalPerez.setPassword(passwordEncoder.encode("123456")); // Contraseña: 123456
        fiscalPerez.setNombreCompleto("Fiscal Pérez");
        fiscalPerez.setRol("FISCAL");
        usuarioRepository.save(fiscalPerez);
        System.out.println("Usuario 'fperez' (pass: 123456) creado.");

        // --- 2. Crear documento de plantilla ---
        // (Asegúrate de tener un archivo 'plantilla_acusacion.docx' en src/main/resources)
        String docId = UUID.randomUUID().toString();
        String storageFileName = docId + ".docx";

        try (InputStream is = new ClassPathResource("plantilla_acusacion.docx").getInputStream()) {
            storageService.save(is, storageFileName);
        } catch (Exception e) {
            System.err.println("No se encontró 'plantilla_acusacion.docx', por favor agrégala a src/main/resources");
            // Si no hay plantilla, creamos el registro de todas formas
        }

        Documento docAcusacion = new Documento(
                docId,
                "Proyecto de Acusación - Caso 001.docx",
                UUID.randomUUID().toString(), // Key inicial de OnlyOffice
                storageFileName // Nombre en el storage
        );

        // --- 3. Crear Caso de Prueba ---
        Caso caso001 = new Caso();
        caso001.setNuc("001-2024-HOMICIDIO");
        caso001.setTitulo("Caso 001 - Homicidio Calificado");
        caso001.setFiscalAsignadoId(fiscalPerez.getId());
        caso001.setEstado(EstadoCaso.REQUIERE_ACUSACION); // ¡Listo para la bandeja!
        caso001.setDocumentos(List.of(docAcusacion));
        casoRepository.save(caso001);

        System.out.println("Caso 001 creado y asignado a 'fperez'.");
    }
}