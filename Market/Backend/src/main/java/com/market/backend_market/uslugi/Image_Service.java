
package com.market.backend_market.uslugi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
public class Image_Service {

    private final Path uploadDir;

    public Image_Service(
            @Value("${app.upload.dir:./Images}") String path
    ) {
        this.uploadDir = Paths.get(path)
                .toAbsolutePath()
                .normalize();
    }

    public String saveImage(
            MultipartFile file,
            Long offerId
    ) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Nie przesłano zdjęcia"
            );
        }

        if (offerId == null || offerId <= 0) {
            throw new IllegalArgumentException(
                    "Nieprawidłowe ID ogłoszenia"
            );
        }

        // Limit 10 MB
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Zdjęcie może mieć maksymalnie 10 MB"
            );
        }

        try {
            byte[] data = file.getBytes();

            String extension = detectExtension(data);

            Files.createDirectories(uploadDir);

            String filename = offerId + extension;

            Path temp = Files.createTempFile(
                    uploadDir,
                    "upload-",
                    ".tmp"
            );

            try {
                Files.write(temp, data);

                Path destination = uploadDir.resolve(filename);

                Files.move(
                        temp,
                        destination,
                        StandardCopyOption.REPLACE_EXISTING
                );

                // Usuwamy ewentualne stare zdjęcia
                // tego ogłoszenia w innych formatach.
                for (String ext :
                        List.of(".jpg", ".jpeg", ".png", ".webp")) {

                    if (!ext.equals(extension)) {
                        Files.deleteIfExists(
                                uploadDir.resolve(offerId + ext)
                        );
                    }
                }

                return filename;

            } finally {
                Files.deleteIfExists(temp);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Nie udało się zapisać zdjęcia",
                    e
            );
        }
    }

    private String detectExtension(byte[] data) {

        if (data.length >= 3
                && (data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }

        if (data.length >= 8
                && (data[0] & 0xFF) == 0x89
                && data[1] == 0x50
                && data[2] == 0x4E
                && data[3] == 0x47
                && data[4] == 0x0D
                && data[5] == 0x0A
                && data[6] == 0x1A
                && data[7] == 0x0A) {
            return ".png";
        }

        if (data.length >= 12
                && asciiEquals(data, 0, "RIFF")
                && asciiEquals(data, 8, "WEBP")) {
            return ".webp";
        }

        throw new IllegalArgumentException(
                "Obsługiwane formaty: JPG, PNG i WebP"
        );
    }

    private boolean asciiEquals(
            byte[] data,
            int offset,
            String text
    ) {
        for (int i = 0; i < text.length(); i++) {
            if (data[offset + i] != (byte) text.charAt(i)) {
                return false;
            }
        }

        return true;
    }

    public void deleteImage(Long offerId) throws IOException {

        for (String extension :
                List.of(".jpg", ".jpeg", ".png", ".webp")) {

            Files.deleteIfExists(
                    uploadDir.resolve(offerId + extension)
            );
        }
    }
}
