package com.tacticianwars.config;

import com.tacticianwars.i18n.Idioma;

import java.util.Objects;

/** Preferencias del usuario (inmutables). Sustituye al campo estático mutable {@code Datos.IdiomaSeleccionado}. */
public record Preferencias(Idioma idioma, Tema tema) {

    public static final Preferencias POR_DEFECTO = new Preferencias(Idioma.ESPANOL, Tema.POR_DEFECTO);

    public Preferencias {
        Objects.requireNonNull(idioma, "idioma");
        Objects.requireNonNull(tema, "tema");
    }

    public Preferencias conIdioma(Idioma nuevo) {
        return new Preferencias(nuevo, tema);
    }

    public Preferencias conTema(Tema nuevo) {
        return new Preferencias(idioma, nuevo);
    }
}
