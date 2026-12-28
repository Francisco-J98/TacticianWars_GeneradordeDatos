package com.tacticianwars.modelo;

import java.util.function.ToIntFunction;

/**
 * Bloque inmutable de las ocho estadísticas, almacenado en primitivas (sin arrays ni boxing).
 * Sustituye a los 16 campos estáticos repetidos en {@code Clases} y {@code Mixto}.
 */
public record Stats(int pv, int ata, int mag, int hab, int vel, int sue, int def, int res) {

    public static final Stats CERO = new Stats(0, 0, 0, 0, 0, 0, 0, 0);

    public int get(Estadistica estadistica) {
        return switch (estadistica) {
            case PV -> pv;
            case ATA -> ata;
            case MAG -> mag;
            case HAB -> hab;
            case VEL -> vel;
            case SUE -> sue;
            case DEF -> def;
            case RES -> res;
        };
    }

    /** Suma de las ocho estadísticas (la «valoración» de un personaje). */
    public int total() {
        return pv + ata + mag + hab + vel + sue + def + res;
    }

    /** Construye un bloque leyendo cada estadística de una fuente externa (spinners, ResultSet…). */
    public static Stats desde(ToIntFunction<Estadistica> fuente) {
        return new Stats(
                fuente.applyAsInt(Estadistica.PV),
                fuente.applyAsInt(Estadistica.ATA),
                fuente.applyAsInt(Estadistica.MAG),
                fuente.applyAsInt(Estadistica.HAB),
                fuente.applyAsInt(Estadistica.VEL),
                fuente.applyAsInt(Estadistica.SUE),
                fuente.applyAsInt(Estadistica.DEF),
                fuente.applyAsInt(Estadistica.RES));
    }
}
