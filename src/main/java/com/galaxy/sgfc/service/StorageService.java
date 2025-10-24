package com.galaxy.sgfc.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class StorageService {

    @Value("${app.storage.path}")
    private String storagePath;

    private Path rootLocation;

    @PostConstruct
    public void init() {
        try {
            // Construye la ruta absoluta DENTRO del contenedor
            rootLocation = Paths.get(storagePath).toAbsolutePath();
            System.out.println(">>> StorageService: Inicializando storage en: " + rootLocation); // Log
            Files.createDirectories(rootLocation); // Intenta crear la carpeta
            System.out.println(">>> StorageService: Carpeta de storage asegurada."); // Log si tiene éxito
        } catch (Exception e) {
            System.err.println("!!! StorageService: NO SE PUDO CREAR LA CARPETA DE STORAGE en " + storagePath);
            e.printStackTrace();
            // Lanza una excepción para detener el arranque si falla
            throw new RuntimeException("No se pudo inicializar el almacenamiento", e);
        }
    }

    public void save(InputStream inputStream, String filename) {
        try {
            Path destinationFile = rootLocation.resolve(Paths.get(filename)).normalize().toAbsolutePath();
            Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            throw new RuntimeException("Error al guardar el archivo", e);
        }
    }

    public Resource load(String filename) {
        try {
            Path file = rootLocation.resolve(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("No se pudo leer el archivo: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error al leer el archivo", e);
        }
    }
}