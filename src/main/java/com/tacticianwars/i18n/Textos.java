package com.tacticianwars.i18n;

import java.util.EnumMap;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Catálogo inmutable de textos para un idioma concreto.
 * <p>
 * Todos los textos se resuelven una sola vez al construir la instancia y se guardan en un
 * {@link EnumMap} (acceso por índice de array, sin hashing ni búsquedas en el bundle en tiempo de
 * ejecución). Al cambiar de idioma se crea una instancia nueva y la anterior queda libre para el GC.
 */
public final class Textos {

    private static final String BUNDLE = "i18n.textos";
    private static final Texto[] CLAVES = Texto.values();

    /**
     * Evita que {@link ResourceBundle} use el idioma del sistema operativo como respaldo: si falta
     * una clave en francés se debe usar el bundle base (español), no el inglés del sistema.
     */
    private static final ResourceBundle.Control SIN_FALLBACK_AL_SISTEMA =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private final Idioma idioma;
    private final EnumMap<Texto, String> valores = new EnumMap<>(Texto.class);

    public Textos(Idioma idioma) {
        this.idioma = idioma;
        final ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE, idioma.locale(), SIN_FALLBACK_AL_SISTEMA);
        for (Texto clave : CLAVES) {
            valores.put(clave, resolver(bundle, clave));
        }
    }

    private static String resolver(ResourceBundle bundle, Texto clave) {
        try {
            return bundle.getString(clave.name());
        } catch (MissingResourceException e) {
            return clave.name();
        }
    }

    public Idioma idioma() {
        return idioma;
    }

    public String get(Texto clave) {
        return valores.get(clave);
    }

    /** Texto con parámetros al estilo {@link String#format(String, Object...)}. */
    public String formato(Texto clave, Object... argumentos) {
        return String.format(idioma.locale(), valores.get(clave), argumentos);
    }

    @Override
    public String toString() {
        return "Textos[" + idioma + "]";
    }
}
