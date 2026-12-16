package com.market.backend_market.controllers;

import com.market.backend_market.uslugi.Image_Service;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/images")
public class Image_Controller {

    private final Image_Service imageService;

    public Image_Controller(Image_Service imageService,
            @org.springframework.beans.factory.annotation.Value("${app.upload.dir:./Images}") String uploadPath) {
        this.imageService = imageService;
        this.uploadDir = Paths.get(uploadPath).toAbsolutePath().normalize();
    }

    private final Path uploadDir;

    @GetMapping("/{adres_zdjecia}")
    public ResponseEntity<Resource> getImage(
            @PathVariable String adres_zdjecia) throws IOException {


        if (!adres_zdjecia.matches("[0-9]+(\\.jpg)?")) {
            return ResponseEntity.badRequest().build();
        }
        Path image = uploadDir.resolve(adres_zdjecia.endsWith(".jpg") ? adres_zdjecia : adres_zdjecia + ".jpg").normalize();

        if (!image.startsWith(uploadDir)) {
            return ResponseEntity.badRequest().build();
        }

        if (!Files.exists(image)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(image.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource);
    }
}