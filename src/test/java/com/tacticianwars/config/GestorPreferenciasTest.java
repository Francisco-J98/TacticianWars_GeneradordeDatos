package com.tacticianwars.config;

import com.tacticianwars.i18n.Idioma;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GestorPreferenciasTest {

    @Test
    void leeElParametrosConfDeLaVersionEclipse(@TempDir Path dir) throws IOException {
        final Path conf = dir.resolve("parametros.conf");
        try (InputStream in = getClass().getResourceAsStream("/parametros-original.conf")) {
            Files.copy(in, conf);
        }
        final Preferencias p = new GestorPreferencias(conf).cargar();
        assertEquals(Idioma.FRANCES, p.idioma());
        assertEquals(Tema.POR_DEFECTO, p.tema());
    }

    @Test
    void guardaYRecuperaIdiomaYTema(@TempDir Path dir) throws IOException {
        final GestorPreferencias gestor = new GestorPreferencias(dir.resolve("parametros.conf"));
        gestor.guardar(new Preferencias(Idioma.INGLES, Tema.CLARO));
        assertEquals(new Preferencias(Idioma.INGLES, Tema.CLARO), gestor.cargar());
    }

    @Test
    void sinFicheroUsaValoresPorDefecto(@TempDir Path dir) {
        assertEquals(Preferencias.POR_DEFECTO, new GestorPreferencias(dir.resolve("no-existe.conf")).cargar());
    }
}
