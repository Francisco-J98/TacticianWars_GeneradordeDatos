package com.tacticianwars.vista;

import com.tacticianwars.modelo.TipoArma;
import com.tacticianwars.util.Utilidades;

import javax.swing.ImageIcon;
import java.awt.Font;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Caché inmutable de imágenes y fuentes, cargada una única vez (idiom «holder» perezoso y seguro
 * entre hilos).
 * <p>
 * En el original cada ventana volvía a leer del disco los mismos PNG (los 8 iconos de arma se
 * cargaban 3 veces) y llamaba a {@code Font.createFont} + 45 {@code deriveFont} por ventana.
 */
public final class Recursos {

    private Recursos() {
        throw new AssertionError("Clase de recursos");
    }

    private static final String RUTA_FUENTE = "/fuentes/pokemon-emerald-pro.ttf";

    public static final String RUTA_AYUDA = "/ayuda/";

    private static final class Holder {
        static final BufferedImage ICONO_VENTANA = Utilidades.imagenRecurso("/graficos/FE.png");
        static final ImageIcon LOGO = Utilidades.icono("/graficos/Logo.png");
        static final ImageIcon MARTH = Utilidades.icono("/graficos/Marth.png");
        static final ImageIcon ABEL = Utilidades.icono("/graficos/Abel.png");
        static final ImageIcon CAIN = Utilidades.icono("/graficos/Cain.png");
        static final Map<TipoArma, ImageIcon> ARMAS;
        static final Font FUENTE_BASE = Utilidades.fuenteRecurso(RUTA_FUENTE, new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        static final Font FUENTE_TITULO = FUENTE_BASE.deriveFont(30f);
        static final Font FUENTE_ESTADISTICA = FUENTE_BASE.deriveFont(24f);

        static {
            final EnumMap<TipoArma, ImageIcon> armas = new EnumMap<>(TipoArma.class);
            for (TipoArma tipo : TipoArma.VALORES) {
                armas.put(tipo, Utilidades.icono(tipo.rutaIcono()));
            }
            ARMAS = Collections.unmodifiableMap(armas);
        }
    }

    /** Fuerza la carga en un hilo de fondo para que la primera ventana no espere al disco. */
    public static void precargar() {
        Holder.ARMAS.size();
    }

    public static List<Image> iconosVentana() {
        return List.of(Holder.ICONO_VENTANA);
    }

    public static ImageIcon logo() {
        return Holder.LOGO;
    }

    public static ImageIcon marth() {
        return Holder.MARTH;
    }

    public static ImageIcon abel() {
        return Holder.ABEL;
    }

    public static ImageIcon cain() {
        return Holder.CAIN;
    }

    public static ImageIcon arma(TipoArma tipo) {
        return Holder.ARMAS.get(tipo);
    }

    /** Fuente «pixel» del juego para títulos. */
    public static Font fuenteTitulo() {
        return Holder.FUENTE_TITULO;
    }

    /** Fuente «pixel» del juego para la ventana de estadísticas. */
    public static Font fuenteEstadistica() {
        return Holder.FUENTE_ESTADISTICA;
    }
}
