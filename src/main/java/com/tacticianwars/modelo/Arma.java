package com.tacticianwars.modelo;

import java.util.Objects;

/** Arma equipable. */
public record Arma(String nombre, int usos, int precioUso, TipoArma tipo, RangoArma rango,
                   int golpe, int danio, int critico, int alcance) {

    public Arma {
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(rango, "rango");
    }

    /** Precio total = número de usos × precio por uso. */
    public int precio() {
        return usos * precioUso;
    }
}
