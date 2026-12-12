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

    @Test
    void deberiaAceptarImagenWebp() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        byte[] firma = {
                'R', 'I', 'F', 'F', 0, 0, 0, 0,
                'W', 'E', 'B', 'P'
        };

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "foto.bin", "application/octet-stream", firma);

        var resultado = service.guardarImagen(archivo);

        assertEquals("image/webp", resultado.contentType());
        assertTrue(resultado.ruta().endsWith(".webp"));
    }

    @Test
    void deberiaAceptarVideoMp4() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        byte[] firma = {0, 0, 0, 12, 'f', 't', 'y', 'p', 0, 0, 0, 0};

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "video.bin", "application/octet-stream", firma);

        var resultado = service.guardarMedia(archivo);

        assertEquals("video/mp4", resultado.contentType());
        assertTrue(resultado.ruta().endsWith(".mp4"));
    }

    @Test
    void deberiaAceptarVideoWebm() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        byte[] firma = {0x1A, 0x45, (byte) 0xDF, (byte) 0xA3};

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "video.bin", "application/octet-stream", firma);

        var resultado = service.guardarMedia(archivo);

        assertEquals("video/webm", resultado.contentType());
        assertTrue(resultado.ruta().endsWith(".webm"));
    }

    @Test
    void deberiaRechazarVideoComoAvatar() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        byte[] firma = {0, 0, 0, 12, 'f', 't', 'y', 'p'};

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "avatar.png", "image/png", firma);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> service.guardarImagen(archivo));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void deberiaRechazarArchivosNulosYVacios() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        var errorNulo = assertThrows(
                ResponseStatusException.class,
                () -> service.guardarMedia(null));

        MockMultipartFile vacio = new MockMultipartFile(
                "archivo", "vacio.png", "image/png", new byte[0]);

        var errorVacio = assertThrows(
                ResponseStatusException.class,
                () -> service.guardarMedia(vacio));

        assertEquals(HttpStatus.BAD_REQUEST, errorNulo.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, errorVacio.getStatusCode());
    }

    @Test
    void deberiaAceptarImagenComoMedia() throws Exception {
        AlmacenamientoService service =
                new AlmacenamientoService(directorioTemporal.toString());

        MockMultipartFile archivo = new MockMultipartFile(
                "archivo", "foto.png", "image/png", FIRMA_PNG);

        var resultado = service.guardarMedia(archivo);

        assertEquals("image/png", resultado.contentType());
        assertTrue(resultado.ruta().endsWith(".png"));
    }



    @Test
    void deberiaRechazarFlujoSinContenido() throws Exception {
        var service = new AlmacenamientoService(directorioTemporal.toString());
        var archivo = org.mockito.Mockito.mock(
                org.springframework.web.multipart.MultipartFile.class);

        org.mockito.Mockito.when(archivo.isEmpty()).thenReturn(false);
        org.mockito.Mockito.when(archivo.getInputStream())
                .thenReturn(new java.io.ByteArrayInputStream(new byte[0]));

        var error = assertThrows(ResponseStatusException.class,
                () -> service.guardarMedia(archivo));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("El archivo es obligatorio", error.getReason());
    }

    @Test
    void deberiaInformarErrorDeLectura() throws Exception {
        var service = new AlmacenamientoService(directorioTemporal.toString());
        var archivo = org.mockito.Mockito.mock(
                org.springframework.web.multipart.MultipartFile.class);

        org.mockito.Mockito.when(archivo.isEmpty()).thenReturn(false);
        org.mockito.Mockito.when(archivo.getInputStream())
                .thenThrow(new java.io.IOException("Error de lectura"));

        var error = assertThrows(ResponseStatusException.class,
                () -> service.guardarMedia(archivo));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        assertEquals("No se pudo leer el archivo", error.getReason());
    }

    @Test
    void deberiaInformarErrorAlGuardarArchivo() throws Exception {
        var service = new AlmacenamientoService(directorioTemporal.toString());
        var archivo = org.mockito.Mockito.mock(
                org.springframework.web.multipart.MultipartFile.class);

        org.mockito.Mockito.when(archivo.isEmpty()).thenReturn(false);
        org.mockito.Mockito.when(archivo.getInputStream())
                .thenReturn(new java.io.ByteArrayInputStream(FIRMA_PNG))
                .thenThrow(new java.io.IOException("Error de almacenamiento"));

        var error = assertThrows(ResponseStatusException.class,
                () -> service.guardarMedia(archivo));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, error.getStatusCode());
        assertEquals("No se pudo guardar el archivo", error.getReason());
    }

    @Test
    void deberiaRechazarFirmasWebpIncompletas() throws Exception {
        var service = new AlmacenamientoService(directorioTemporal.toString());

        for (int i = 8; i <= 11; i++) {
            byte[] firma = {
                    'R', 'I', 'F', 'F', 0, 0, 0, 0,
                    'W', 'E', 'B', 'P'
            };

            firma[i] = 'X';

            var archivo = new MockMultipartFile(
                    "archivo", "foto.webp", "image/webp", firma);

            var error = assertThrows(ResponseStatusException.class,
                    () -> service.guardarMedia(archivo));

            assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        }
    }

    @Test
    void deberiaRechazarFirmasMp4Incompletas() throws Exception {
        var service = new AlmacenamientoService(directorioTemporal.toString());

        for (int i = 5; i <= 7; i++) {
            byte[] firma = {
                    0, 0, 0, 12, 'f', 't', 'y', 'p', 0, 0, 0, 0
            };

            firma[i] = 'X';

            var archivo = new MockMultipartFile(
                    "archivo", "video.mp4", "video/mp4", firma);

            var error = assertThrows(ResponseStatusException.class,
                    () -> service.guardarMedia(archivo));

            assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        }
    }

}
