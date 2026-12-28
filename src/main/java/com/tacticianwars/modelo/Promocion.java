package com.tacticianwars.modelo;

import java.util.Objects;

/** Rama de promoción: una clase básica promociona a otra clase. */
public record Promocion(String basica, String promocionada) {

    public Promocion {
        Objects.requireNonNull(basica, "basica");
        Objects.requireNonNull(promocionada, "promocionada");
    }
}
