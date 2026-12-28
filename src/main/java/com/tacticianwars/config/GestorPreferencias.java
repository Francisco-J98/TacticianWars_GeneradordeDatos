package com.tacticianwars.config;

import com.tacticianwars.i18n.Idioma;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Lee y guarda {@code parametros.conf} en la carpeta personal del usuario, con el mismo formato y
 * la misma clave {@code Idioma} que la versión original (los ficheros existentes siguen valiendo).
 * <p>
 * Usa NIO ({@link Files}) y try-with-resources: el original no cerraba el flujo si
 * {@code Properties.load} lanzaba una excepción, y llamaba a {@code System.exit} al guardar.
 */
public final class GestorPreferencias {

    private static final String CLAVE_IDIOMA = "Idioma";
    private static final String CLAVE_TEMA = "Tema";
    private static final String CABECERA = """
             Fichero de parámetros Tactician Wars #
            ########IDIOMAS########
            # 0: Español          #
            # 1: English          #
            # 2: Français         #
            # Próxi. más idiomas  #
            #######################
            ##########TEMAS########
            # macDark, dark,      #
            # macLight, light     #
            #######################""";

    private final Path fichero;

    public GestorPreferencias(Path fichero) {
        this.fichero = fichero;
    }

    /** Fichero por defecto: {@code ~/parametros.conf}, igual que en la versión de Eclipse. */
    public static GestorPreferencias porDefecto() {
        return new GestorPreferencias(Path.of(System.getProperty("user.home"), "parametros.conf"));
    }

    public Preferencias cargar() {
        if (!Files.isRegularFile(fichero)) {
            return Preferencias.POR_DEFECTO;
        }
        final Properties props = new Properties();
        try (InputStream in = Files.newInputStream(fichero)) {
            props.load(in);
        } catch (IOException e) {
            return Preferencias.POR_DEFECTO;
        }
        return new Preferencias(
                Idioma.desdeCodigo(props.getProperty(CLAVE_IDIOMA)),
                Tema.desdeCodigo(props.getProperty(CLAVE_TEMA)));
    }

    public void guardar(Preferencias preferencias) throws IOException {
        final Properties props = new Properties();
        props.setProperty(CLAVE_IDIOMA, preferencias.idioma().codigo());
        props.setProperty(CLAVE_TEMA, preferencias.tema().codigo());
        try (OutputStream out = Files.newOutputStream(fichero)) {
            props.store(out, CABECERA);
        }
    }
}
