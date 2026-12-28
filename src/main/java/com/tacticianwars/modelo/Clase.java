package com.tacticianwars.modelo;

import java.util.Objects;

/**
 * Clase de unidad (Caballero, Jinete…). Inmutable: reemplaza a la antigua {@code Clases}, que
 * guardaba todo en campos {@code static} mutables compartidos por toda la aplicación.
 *
 * @param base        estadísticas iniciales
 * @param maximo      valores máximos alcanzables
 * @param constitucion CON (3-20)
 * @param movimiento  MOV (0-10)
 */
public record Clase(String nombre, Stats base, Stats maximo, int constitucion, int movimiento,
                    NivelesArma armas, String descripcion) {

    public static final int CON_MIN = 3;
    public static final int CON_MAX = 20;
    public static final int MOV_MAX = 10;

    public Clase {
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(base, "base");
        Objects.requireNonNull(maximo, "maximo");
        Objects.requireNonNull(armas, "armas");
        descripcion = descripcion == null ? "" : descripcion;
    }

    /**
     * Devuelve la primera estadística cuyo máximo es inferior a la base, o {@code null} si todas son
     * válidas. La BD lo impide con un {@code CHECK}; validarlo antes evita un error SQL opaco.
     */
    public Estadistica primeraMaximoInvalido() {
        for (Estadistica e : Estadistica.VALORES) {
            if (maximo.get(e) < base.get(e)) {
                return e;
            }
        }
        return null;
    }
}
