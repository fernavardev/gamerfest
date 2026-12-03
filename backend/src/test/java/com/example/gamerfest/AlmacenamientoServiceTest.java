package com.example.gamerfest;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

class AlmacenamientoServiceTest {

    private static final byte[] FIRMA_PNG = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    private static final byte[] FIRMA_JPEG = {
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0};

    @TempDir
    Path directorioTemporal;

    @Test
    void deberiaRechazarArchivosQueNoSeanImagenes() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "documento.pdf", "application/pdf",
                new byte[]{1, 2, 3});

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.guardarImagen(archivo));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void deberiaRechazarPayloadFalsoAunqueContentTypeSeaImagen() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "malware.png", "image/png",
                "<% out.println(\"xss\"); %>".getBytes());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.guardarImagen(archivo));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void deberiaAceptarPngRealAunqueContentTypeYExtensionMientan() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "foto.exe", "application/octet-stream", FIRMA_PNG);

        AlmacenamientoService.ArchivoGuardado guardado =
                service.guardarImagen(archivo);

        assertEquals("image/png", guardado.contentType());
        assertTrue(guardado.ruta().endsWith(".png"));
        assertTrue(guardado.ruta().startsWith("/uploads/"));
    }

    @Test
    void deberiaAceptarJpegRealYUsarExtensionSegura() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "avatar.gif", "image/gif", FIRMA_JPEG);

        AlmacenamientoService.ArchivoGuardado guardado =
                service.guardarImagen(archivo);

        assertEquals("image/jpeg", guardado.contentType());
        assertTrue(guardado.ruta().endsWith(".jpg"));
    }

    @Test
    void deberiaRechazarMediaConFirmaDesconocida() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "clip.mp4", "video/mp4",
                new byte[]{0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07});

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> service.guardarMedia(archivo));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }
}
