package com.tacticianwars.datos;

import com.tacticianwars.modelo.Arma;
import com.tacticianwars.modelo.Clase;
import com.tacticianwars.modelo.NivelesArma;
import com.tacticianwars.modelo.Objeto;
import com.tacticianwars.modelo.Personaje;
import com.tacticianwars.modelo.Promocion;
import com.tacticianwars.modelo.RangoArma;
import com.tacticianwars.modelo.Sexo;
import com.tacticianwars.modelo.Stats;
import com.tacticianwars.modelo.TipoArma;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas contra una copia de la base de datos real del proyecto Eclipse. */
class RepositoriosTest {

    @TempDir
    Path dir;
    private Repositorios repos;

    @BeforeEach
    void abrirCopia() throws IOException {
        final Path bd = dir.resolve("TacticianWars.db");
        try (InputStream in = getClass().getResourceAsStream("/TacticianWars-original.db")) {
            Files.copy(in, bd);
        }
        repos = Repositorios.abrir("jdbc:sqlite:" + bd);
    }

    @AfterEach
    void cerrar() {
        repos.close();
    }

    @Test
    void leeTodosLosDatosDeLaBdOriginal() {
        assertEquals(35, repos.clases().listar().size());
        assertEquals(12, repos.personajes().listar().size());
        assertEquals(7, repos.afinidades().listarAfinidades().size());
        assertEquals(18, repos.afinidades().listarPromociones().size());

        final Clase caballero = repos.clases().buscar("Caballero").orElseThrow();
        assertEquals(new Stats(18, 8, 0, 4, 2, 0, 11, 0), caballero.base());
        assertEquals(new Stats(60, 30, 20, 26, 23, 30, 30, 22), caballero.maximo());
        assertEquals(13, caballero.constitucion());
        assertEquals(4, caballero.movimiento());
        assertEquals(31, caballero.armas().lanza());

        final Personaje marth = repos.personajes().listar().getFirst();
        assertEquals("Marth", marth.nombre());
        assertEquals(Sexo.MASCULINO, marth.sexo());
        assertTrue(marth.lord());
        assertEquals("Luz", marth.afinidad());
    }

    @Test
    void insertaModificaYBorraClaseEnCascada() {
        final Clase nueva = new Clase("Pruebas", new Stats(20, 5, 5, 5, 5, 5, 5, 5),
                new Stats(60, 25, 25, 25, 25, 25, 25, 25), 7, 5, new NivelesArma(31, 0, 0, 0, 0, 0, 0, 0), "d'Artagnan");
        repos.clases().insertar(nueva);
        repos.personajes().insertar(new Personaje("Tester", Sexo.FEMENINO, "Pruebas", 3,
                new Stats(20, 5, 5, 5, 5, 5, 5, 5), new Stats(50, 40, 10, 40, 40, 30, 20, 10), "Luz", false,
                NivelesArma.CERO, ""));
        repos.afinidades().insertarPromocion(new Promocion("Pruebas", "Caballero"));

        final Clase editada = new Clase("Pruebas", nueva.base(), nueva.maximo(), 9, 6, nueva.armas(), "otra");
        repos.clases().actualizar(editada);
        assertEquals(editada, repos.clases().buscar("Pruebas").orElseThrow());

        repos.clases().eliminar("Pruebas");
        assertTrue(repos.clases().buscar("Pruebas").isEmpty());
        assertFalse(repos.personajes().listar().stream().anyMatch(p -> p.nombre().equals("Tester")));
        assertEquals(18, repos.afinidades().listarPromociones().size());
    }

    @Test
    void elCheckDeLaBdRechazaMaximoMenorQueBase() {
        final Clase invalida = new Clase("Mala", new Stats(30, 0, 0, 0, 0, 0, 0, 0),
                new Stats(10, 0, 0, 0, 0, 0, 0, 0), 5, 5, NivelesArma.CERO, "");
        assertEquals(com.tacticianwars.modelo.Estadistica.PV, invalida.primeraMaximoInvalido());
        assertThrows(AccesoDatosException.class, () -> repos.clases().insertar(invalida));
    }

    @Test
    void objetosYArmas() {
        repos.utiles().insertar(new Objeto("Vulnerario", 3, 100));
        repos.utiles().insertar(new Arma("Espada de hierro", 46, 10, TipoArma.ESPADA, RangoArma.E, 90, 5, 0, 1));
        assertEquals(300, repos.utiles().listarObjetos().getFirst().precio());
        final Arma arma = repos.utiles().listarArmas().getFirst();
        assertEquals(TipoArma.ESPADA, arma.tipo());
        assertEquals(460, arma.precio());
        repos.utiles().eliminarArma("Espada de hierro");
        repos.utiles().eliminarObjeto("Vulnerario");
        assertTrue(repos.utiles().listarArmas().isEmpty());
        assertTrue(repos.utiles().listarObjetos().isEmpty());
    }

    @Test
    void borrarAfinidadBorraSusPersonajes() {
        final long conLuz = repos.personajes().listar().stream().filter(p -> p.afinidad().equals("Luz")).count();
        assertTrue(conLuz > 0);
        repos.afinidades().eliminarAfinidad("Luz");
        assertEquals(12 - conLuz, repos.personajes().listar().size());
        assertEquals(6, repos.afinidades().listarAfinidades().size());
    }

    @Test
    void lasSentenciasGeneradasTienenElNumeroCorrectoDeParametros() {
        assertEquals(28, Sql.CLASES_INSERTAR.chars().filter(c -> c == '?').count());
        assertEquals(28, Sql.CLASES_ACTUALIZAR.chars().filter(c -> c == '?').count());
        assertEquals(32, Sql.PERSONAJES_INSERTAR.chars().filter(c -> c == '?').count());
        assertEquals(19, Sql.PERSONAJES_ACTUALIZAR.chars().filter(c -> c == '?').count());
    }
}
