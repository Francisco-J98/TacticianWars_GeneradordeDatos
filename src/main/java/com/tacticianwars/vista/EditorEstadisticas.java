package com.tacticianwars.vista;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Estadistica;
import com.tacticianwars.modelo.Personaje;
import com.tacticianwars.modelo.Stats;
import com.tacticianwars.util.Utilidades;
import net.miginfocom.swing.MigLayout;

import javax.swing.JPanel;
import javax.swing.JSpinner;
import java.util.function.Function;

/**
 * Rejilla reutilizable de las 8 estadísticas con dos columnas de spinners (base + máximo, o base +
 * crecimiento).
 * <p>
 * Reemplaza los 16 spinners declarados, posicionados con {@code setBounds} y leídos uno a uno que
 * estaban copiados en cuatro sitios (pestaña Clases, pestaña Personajes, VenModClase y
 * VenModPersonaje). Los spinners se guardan en arrays indexados por {@link Estadistica#ordinal()}.
 */
public final class EditorEstadisticas extends JPanel {

    /** Límites de un spinner. */
    public record Rango(int inicial, int min, int max) {
    }

    private static final Rango PV_CLASE = new Rango(1, 1, 120);
    private static final Rango STAT_BASE = new Rango(0, 0, 65);
    private static final Rango STAT_MAX = new Rango(1, 1, 65);
    private static final Rango SUE_BASE = new Rango(0, 0, 45);
    private static final Rango SUE_MAX = new Rango(1, 1, 45);
    private static final Rango CRECIMIENTO = new Rango(0, 0, Personaje.CRECIMIENTO_MAX);

    private final JSpinner[] primera = new JSpinner[Estadistica.TOTAL];
    private final JSpinner[] segunda = new JSpinner[Estadistica.TOTAL];

    private EditorEstadisticas(Textos textos, Texto cabeceraSegunda,
                               Function<Estadistica, Rango> rangoPrimera,
                               Function<Estadistica, Rango> rangoSegunda) {
        super(new MigLayout("insets 0, gapy 6", "[right]8[60!]6[60!]24[right]8[60!]6[60!]"));
        setOpaque(false);

        final String base = textos.get(Texto.BASE);
        final String otra = textos.get(cabeceraSegunda);
        add(Utilidades.etiquetaSecundaria(""), "");
        add(Utilidades.etiquetaSecundaria(base), "center");
        add(Utilidades.etiquetaSecundaria(otra), "center");
        add(Utilidades.etiquetaSecundaria(""), "");
        add(Utilidades.etiquetaSecundaria(base), "center");
        add(Utilidades.etiquetaSecundaria(otra), "center, wrap");

        // 4 filas x 2 bloques: PV/ATA/MAG/HAB a la izquierda, VEL/SUE/DEF/RES a la derecha.
        final int mitad = Estadistica.TOTAL / 2;
        for (int fila = 0; fila < mitad; fila++) {
            agregarFila(textos, Estadistica.VALORES[fila], rangoPrimera, rangoSegunda, false);
            agregarFila(textos, Estadistica.VALORES[fila + mitad], rangoPrimera, rangoSegunda, true);
        }
    }

    private void agregarFila(Textos textos, Estadistica e, Function<Estadistica, Rango> r1,
                             Function<Estadistica, Rango> r2, boolean finDeFila) {
        final Rango a = r1.apply(e);
        final Rango b = r2.apply(e);
        final int i = e.ordinal();
        primera[i] = Utilidades.spinner(a.inicial(), a.min(), a.max(), 1);
        segunda[i] = Utilidades.spinner(b.inicial(), b.min(), b.max(), 1);
        add(Utilidades.etiqueta(textos.get(e.texto())));
        add(primera[i], "growx");
        add(segunda[i], finDeFila ? "growx, wrap" : "growx");
    }

    /** Editor de clase: base y valor máximo. */
    public static EditorEstadisticas paraClase(Textos textos) {
        return new EditorEstadisticas(textos, Texto.MAXIMO,
                e -> switch (e) {
                    case PV -> PV_CLASE;
                    case SUE -> SUE_BASE;
                    default -> STAT_BASE;
                },
                e -> switch (e) {
                    case PV -> PV_CLASE;
                    case SUE -> SUE_MAX;
                    default -> STAT_MAX;
                });
    }

    /** Editor de personaje: base y porcentaje de crecimiento. */
    public static EditorEstadisticas paraPersonaje(Textos textos) {
        return new EditorEstadisticas(textos, Texto.CRECIMIENTO,
                e -> e == Estadistica.PV ? PV_CLASE : STAT_BASE,
                e -> CRECIMIENTO);
    }

    public Stats primera() {
        return Stats.desde(e -> Utilidades.valor(primera[e.ordinal()]));
    }

    public Stats segunda() {
        return Stats.desde(e -> Utilidades.valor(segunda[e.ordinal()]));
    }

    public void cargar(Stats valoresPrimera, Stats valoresSegunda) {
        for (Estadistica e : Estadistica.VALORES) {
            Utilidades.fijar(primera[e.ordinal()], valoresPrimera.get(e));
            Utilidades.fijar(segunda[e.ordinal()], valoresSegunda.get(e));
        }
    }
}
