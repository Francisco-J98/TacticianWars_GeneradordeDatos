package com.tacticianwars.modelo;

/** Rango mínimo necesario para empuñar un arma, de menor (E) a mayor (S). */
public enum RangoArma {
    E, D, C, B, A, S;

    public static final RangoArma[] VALORES = values();

    public static RangoArma desdeBd(String valor) {
        if (valor != null) {
            for (RangoArma rango : VALORES) {
                if (rango.name().equalsIgnoreCase(valor.strip())) {
                    return rango;
                }
            }
        }
        return E;
    }
}
