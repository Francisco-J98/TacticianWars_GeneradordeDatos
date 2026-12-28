package com.tacticianwars.modelo;

import com.tacticianwars.i18n.Texto;

/** Sexo del personaje; {@code codigo} es el carácter guardado en la columna {@code SEXO}. */
public enum Sexo {

    MASCULINO("M", Texto.HOMBRE),
    FEMENINO("F", Texto.MUJER);

    private final String codigo;
    private final Texto texto;

    Sexo(String codigo, Texto texto) {
        this.codigo = codigo;
        this.texto = texto;
    }

    public String codigo() {
        return codigo;
    }

    public Texto texto() {
        return texto;
    }

    public static Sexo desdeCodigo(String codigo) {
        return FEMENINO.codigo.equalsIgnoreCase(codigo) ? FEMENINO : MASCULINO;
    }
}
