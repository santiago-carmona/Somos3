/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.somos3.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 *
 * @author santi
 */

@Service
public class ImagenService {

    private static final Set<String> PERMITIDAS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    @Value("${app.uploads.dir}")
    private String uploadsDir;

    // Guarda la imagen en la carpeta uploads/ y devuelve la ruta que se guarda en ruta_imagen
    public String uploadImage(MultipartFile archivo, String carpeta, Integer id) throws IOException {
        String original = archivo.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf(".")).toLowerCase();
        }
        if (!PERMITIDAS.contains(ext)) {
            throw new IOException("Tipo de archivo no permitido");
        }
        // el timestamp evita que el navegador muestre la imagen vieja al actualizar
        String nombre = "img" + String.format("%014d", id) + "-" + System.currentTimeMillis() + ext;
        Path dir = Paths.get(uploadsDir, carpeta).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        Files.copy(archivo.getInputStream(), dir.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + carpeta + "/" + nombre;
    }
}
