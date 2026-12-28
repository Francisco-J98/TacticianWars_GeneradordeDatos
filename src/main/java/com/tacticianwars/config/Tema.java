package com.tacticianwars.config;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatIntelliJLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import com.tacticianwars.i18n.Texto;

import java.util.function.Supplier;

/**
 * Temas FlatLaf disponibles. Sustituye al antiguo checkbox «FONDO», que solo pintaba de blanco,
 * gris o azul el fondo de las pestañas.
 */
public enum Tema {

    MAC_OSCURO("macDark", Texto.TEMA_MAC_OSCURO, FlatMacDarkLaf::new),
    OSCURO("dark", Texto.TEMA_OSCURO, FlatDarkLaf::new),
    MAC_CLARO("macLight", Texto.TEMA_MAC_CLARO, FlatMacLightLaf::new),
    CLARO("light", Texto.TEMA_CLARO, FlatIntelliJLaf::new);

    public static final Tema[] VALORES = values();
    public static final Tema POR_DEFECTO = MAC_OSCURO;

    private final String codigo;
    private final Texto texto;
    private final Supplier<FlatLaf> fabrica;

    Tema(String codigo, Texto texto, Supplier<FlatLaf> fabrica) {
        this.codigo = codigo;
        this.texto = texto;
        this.fabrica = fabrica;
    }

    public String codigo() {
        return codigo;
    }

    public Texto texto() {
        return texto;
    }

    public FlatLaf crearLookAndFeel() {
        return fabrica.get();
    }

    public static Tema desdeCodigo(String codigo) {
        for (Tema tema : VALORES) {
            if (tema.codigo.equalsIgnoreCase(codigo)) {
                return tema;
            }
        }
        return POR_DEFECTO;
    }
}
