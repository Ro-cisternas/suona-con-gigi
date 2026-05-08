package it.generation.suonacongigi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path profilePictureLocation;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.profilePictureLocation = Paths.get(uploadDir, "profile-pictures")
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(this.profilePictureLocation);
        } catch (IOException e) {
            throw new RuntimeException("Impossibile creare la cartella di upload: " + this.profilePictureLocation, e);
        }
    }

    public String storeProfilePicture(MultipartFile file, String prefix) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Immagine di profilo vuota o assente");
        }

        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(originalFileName);
        String fileName = String.format("%s_%s%s",
                prefix,
                UUID.randomUUID().toString(),
                extension != null ? "." + extension : "");

        try {
            Path targetLocation = profilePictureLocation.resolve(fileName).normalize();
            if (!targetLocation.getParent().equals(profilePictureLocation)) {
                throw new IllegalArgumentException("Nome file non valido: " + fileName);
            }

            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            return ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/profile-pictures/")
                    .path(fileName)
                    .toUriString();
        } catch (IOException ex) {
            throw new RuntimeException("Impossibile salvare l'immagine di profilo. Riprova.", ex);
        }
    }
}
