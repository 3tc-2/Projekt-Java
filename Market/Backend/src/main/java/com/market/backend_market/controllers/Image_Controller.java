
package com.market.backend_market.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/images")
public class Image_Controller {

    private final Path uploadDir;

    public Image_Controller(
            @Value("${app.upload.dir:./Images}")
            String uploadPath
    ) {
        this.uploadDir = Paths.get(uploadPath)
                .toAbsolutePath()
                .normalize();
    }

    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> getImage(
            @PathVariable String filename
    ) throws IOException {

        // Dopuszczamy ID oraz bezpieczne nazwy z rozszerzeniem.
        if (!filename.matches(
                "[a-zA-Z0-9_-]+(\\.(?i:jpg|jpeg|png|webp))?"
        )) {
            return ResponseEntity.badRequest().build();
        }

        Path image = uploadDir.resolve(filename).normalize();

        // Jeżeli podano ID bez rozszerzenia,
        // szukamy zdjęcia w obsługiwanych formatach.
        if (!filename.contains(".")) {
            image = null;

            for (String extension :
                    List.of(".jpg", ".jpeg", ".png", ".webp")) {

                Path candidate = uploadDir
                        .resolve(filename + extension)
                        .normalize();

                if (Files.isRegularFile(candidate)) {
                    image = candidate;
                    break;
                }
            }

            if (image == null) {
                return ResponseEntity.notFound().build();
            }
        }

        if (!image.startsWith(uploadDir)) {
            return ResponseEntity.badRequest().build();
        }

        if (!Files.isRegularFile(image)
                || !Files.isReadable(image)) {
            return ResponseEntity.notFound().build();
        }

        String lowerName = image.getFileName()
                .toString()
                .toLowerCase(java.util.Locale.ROOT);

        MediaType contentType;

        if (lowerName.endsWith(".png")) {
            contentType = MediaType.IMAGE_PNG;
        } else if (lowerName.endsWith(".webp")) {
            contentType = MediaType.parseMediaType("image/webp");
        } else {
            contentType = MediaType.IMAGE_JPEG;
        }

        Resource resource = new UrlResource(image.toUri());

        return ResponseEntity.ok()
                .contentType(contentType)
                .body(resource);
    }
}
