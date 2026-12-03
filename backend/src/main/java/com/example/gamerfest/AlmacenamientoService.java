package com.example.gamerfest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AlmacenamientoService {

    public record ArchivoGuardado(String ruta, String contentType) {
    }

    private record TipoDetectado(String contentType, String extension) {
    }

    private static final Set<String> TIPOS_IMAGEN = Set.of(
            "image/jpeg", "image/png", "image/webp");

    private static final Set<String> TIPOS_VIDEO = Set.of(
            "video/mp4", "video/webm");

    private static final byte[] FIRMA_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] FIRMA_PNG = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] FIRMA_WEBM = {
            0x1A, 0x45, (byte) 0xDF, (byte) 0xA3};
    private static final byte[] MARCA_RIFF = {'R', 'I', 'F', 'F'};
    private static final byte[] MARCA_WEBP = {'W', 'E', 'B', 'P'};
    private static final byte[] MARCA_FTYP = {'f', 't', 'y', 'p'};

    private final Path directorioBase;

    public AlmacenamientoService(
            @Value("${gamerfest.upload-dir:uploads}") String uploadDir)
            throws IOException {

        this.directorioBase = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.directorioBase);
    }

    public ArchivoGuardado guardarImagen(MultipartFile archivo) {
        TipoDetectado tipo = detectarTipo(archivo);
        if (!TIPOS_IMAGEN.contains(tipo.contentType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de imagen no permitido: " + tipo.contentType());
        }
        return guardarArchivo(archivo, tipo);
    }

    public ArchivoGuardado guardarMedia(MultipartFile archivo) {
        TipoDetectado tipo = detectarTipo(archivo);
        if (!TIPOS_IMAGEN.contains(tipo.contentType())
                && !TIPOS_VIDEO.contains(tipo.contentType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tipo de archivo no permitido: " + tipo.contentType()
                            + ". Usá JPG, PNG, WebP, MP4 o WebM.");
        }
        return guardarArchivo(archivo, tipo);
    }

    private TipoDetectado detectarTipo(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El archivo es obligatorio");
        }

        byte[] cabecera = leerCabecera(archivo);
        TipoDetectado tipo = detectarPorFirma(cabecera);
        if (tipo == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se pudo determinar el tipo de archivo por su firma");
        }
        return tipo;
    }

    private byte[] leerCabecera(MultipartFile archivo) {
        try (InputStream entrada = archivo.getInputStream()) {
            byte[] buffer = new byte[12];
            int leidos = entrada.readNBytes(buffer, 0, buffer.length);
            if (leidos <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "El archivo es obligatorio");
            }
            return Arrays.copyOf(buffer, leidos);
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se pudo leer el archivo",
                    e);
        }
    }

    private TipoDetectado detectarPorFirma(byte[] cabecera) {
        if (empiezaCon(cabecera, FIRMA_JPEG)) {
            return new TipoDetectado("image/jpeg", ".jpg");
        }
        if (empiezaCon(cabecera, FIRMA_PNG)) {
            return new TipoDetectado("image/png", ".png");
        }
        if (esWebp(cabecera)) {
            return new TipoDetectado("image/webp", ".webp");
        }
        if (esMp4(cabecera)) {
            return new TipoDetectado("video/mp4", ".mp4");
        }
        if (empiezaCon(cabecera, FIRMA_WEBM)) {
            return new TipoDetectado("video/webm", ".webm");
        }
        return null;
    }

    private boolean esWebp(byte[] cabecera) {
        return cabecera.length >= 12
                && empiezaCon(cabecera, MARCA_RIFF)
                && cabecera[8] == MARCA_WEBP[0]
                && cabecera[9] == MARCA_WEBP[1]
                && cabecera[10] == MARCA_WEBP[2]
                && cabecera[11] == MARCA_WEBP[3];
    }

    private boolean esMp4(byte[] cabecera) {
        return cabecera.length >= 8
                && cabecera[4] == MARCA_FTYP[0]
                && cabecera[5] == MARCA_FTYP[1]
                && cabecera[6] == MARCA_FTYP[2]
                && cabecera[7] == MARCA_FTYP[3];
    }

    private boolean empiezaCon(byte[] datos, byte[] firma) {
        if (datos.length < firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if (datos[i] != firma[i]) {
                return false;
            }
        }
        return true;
    }

    private ArchivoGuardado guardarArchivo(
            MultipartFile archivo, TipoDetectado tipo) {
        String nombreArchivo = UUID.randomUUID() + tipo.extension();
        Path destino = directorioBase.resolve(nombreArchivo).normalize();

        if (!destino.startsWith(directorioBase)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Nombre de archivo inválido");
        }

        try {
            Files.copy(
                    archivo.getInputStream(),
                    destino,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar el archivo",
                    e);
        }

        return new ArchivoGuardado(
                "/uploads/" + nombreArchivo, tipo.contentType());
    }
}
