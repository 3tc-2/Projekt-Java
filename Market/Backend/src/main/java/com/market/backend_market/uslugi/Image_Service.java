package com.market.backend_market.uslugi;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class Image_Service {

    private final Path uploadDir;

    public Image_Service(@Value("${app.upload.dir:./Images}") String path) {
        this.uploadDir = Paths.get(path).toAbsolutePath().normalize();
    }

    public String saveImage(MultipartFile file, Long offerId) {

        try {
            Files.createDirectories(uploadDir);

            String filename = offerId + ".jpg";

            Path destination = uploadDir.resolve(filename);

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return filename;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Nie udało się zapisać zdjęcia", e
            );
        }
    }

    public void deleteImage(Long offerId) throws IOException {

        Path image = uploadDir.resolve(offerId + ".jpg");

        Files.deleteIfExists(image);
    }
}
