package com.ragassistant.infrastructure.file;

import com.ragassistant.exception.FileStorageException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadDir;

    public FileStorageService(@Value("${app.file.upload-dir}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).normalize().toAbsolutePath();
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new FileStorageException("Não foi possível criar o diretório de upload: " + uploadDir, e);
        }
    }

    public String store(InputStream inputStream, String originalFilename) {
        var extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        var storedFilename = UUID.randomUUID() + extension;
        var targetPath = uploadDir.resolve(storedFilename);
        try {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            return storedFilename;
        } catch (IOException e) {
            throw new FileStorageException("Erro ao salvar o arquivo: " + storedFilename, e);
        }
    }

    public Path load(String filename) {
        var path = uploadDir.resolve(filename).normalize();
        if (!path.startsWith(uploadDir)) {
            throw new FileStorageException("Tentativa de acesso fora do diretório de upload", null);
        }
        if (!Files.exists(path)) {
            throw new FileStorageException("Arquivo não encontrado: " + filename, null);
        }
        return path;
    }

    public InputStream read(String filename) {
        try {
            return Files.newInputStream(load(filename));
        } catch (IOException e) {
            throw new FileStorageException("Erro ao ler o arquivo: " + filename, e);
        }
    }

    public void delete(String filename) {
        try {
            Files.deleteIfExists(load(filename));
        } catch (IOException e) {
            throw new FileStorageException("Erro ao remover o arquivo: " + filename, e);
        }
    }
}
