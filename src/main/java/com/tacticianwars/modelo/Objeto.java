package com.tacticianwars.modelo;

import java.util.Objects;

/** Objeto consumible (vulnerario, llave…). */
public record Objeto(String nombre, int usos, int precioUso) {

    public static final int USOS_MAX = 99;
    public static final int PRECIO_USO_MAX = 20_000;

    public Objeto {
        Objects.requireNonNull(nombre, "nombre");
    }

    /** Precio total = número de usos × precio por uso. */
    public int precio() {
        return usos * precioUso;
    }
}
