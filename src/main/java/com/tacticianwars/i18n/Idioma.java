package com.tacticianwars.i18n;

import java.util.Locale;

/**
 * Idiomas soportados. El {@code codigo} coincide con el valor guardado en {@code parametros.conf}
 * por la versión original, de modo que la configuración existente sigue siendo válida.
 */
public enum Idioma {

    ESPANOL("0", "Español", Locale.of("es")),
    INGLES("1", "English", Locale.of("en")),
    FRANCES("2", "Français", Locale.of("fr"));

    private static final Idioma[] VALORES = values();

    private final String codigo;
    private final String nombreNativo;
    private final Locale locale;

    Idioma(String codigo, String nombreNativo, Locale locale) {
        this.codigo = codigo;
        this.nombreNativo = nombreNativo;
        this.locale = locale;
    }

    public String codigo() {
        return codigo;
    }

    public String nombreNativo() {
        return nombreNativo;
    }

    public Locale locale() {
        return locale;
    }

    /** Devuelve el idioma asociado al código o {@link #ESPANOL} si no se reconoce. */
    public static Idioma desdeCodigo(String codigo) {
        if (codigo != null) {
            final String limpio = codigo.strip();
            for (Idioma idioma : VALORES) {
                if (idioma.codigo.equals(limpio)) {
                    return idioma;
                }
            }
        }
        return ESPANOL;
    }

    @Override
    public String toString() {
        return nombreNativo;
    }
}
