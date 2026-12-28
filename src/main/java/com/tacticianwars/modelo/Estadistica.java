package com.tacticianwars.modelo;

import com.tacticianwars.i18n.Texto;

import java.awt.Color;

/**
 * Las ocho estadísticas de combate. El nombre de cada constante coincide con el sufijo de las
 * columnas de la base de datos ({@code BPV}/{@code MPV} en Clases, {@code PV}/{@code GPV} en
 * Personajes), lo que permite generar el SQL sin repetir 8 veces cada nombre de columna.
 */
public enum Estadistica {

    PV(Texto.PV, new Color(0x4C, 0xAF, 0x50)),
    ATA(Texto.ATA, new Color(0xE5, 0x48, 0x4D)),
    MAG(Texto.MAG, new Color(0x5B, 0x7F, 0xF0)),
    HAB(Texto.HAB, new Color(0xF0, 0x9A, 0x3E)),
    VEL(Texto.VEL, new Color(0x3F, 0xC1, 0xB0)),
    SUE(Texto.SUE, new Color(0xE8, 0xC5, 0x47)),
    DEF(Texto.DEF, new Color(0x4A, 0x9F, 0xE0)),
    RES(Texto.RES, new Color(0xA1, 0x6A, 0xD8));

    /** Copia única de {@code values()}: evita clonar el array en cada iteración. */
    public static final Estadistica[] VALORES = values();
    public static final int TOTAL = VALORES.length;

    private final Texto texto;
    private final Color color;

    Estadistica(Texto texto, Color color) {
        this.texto = texto;
        this.color = color;
    }

    public Texto texto() {
        return texto;
    }

    /** Color de acento usado en las barras de la ventana de estadísticas. */
    public Color color() {
        return color;
    }

    /** Columna de la estadística base de una clase (p. ej. {@code BPV}). */
    public String columnaBaseClase() {
        return "B" + name();
    }

    /** Columna del valor máximo de una clase (p. ej. {@code MPV}). */
    public String columnaMaximoClase() {
        return "M" + name();
    }

    /** Columna de la estadística base de un personaje (p. ej. {@code PV}). */
    public String columnaBasePersonaje() {
        return name();
    }

    /** Columna del porcentaje de crecimiento de un personaje (p. ej. {@code GPV}). */
    public String columnaCrecimientoPersonaje() {
        return "G" + name();
    }
}
