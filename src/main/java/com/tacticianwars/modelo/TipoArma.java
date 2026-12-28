package com.tacticianwars.modelo;

import com.tacticianwars.i18n.Texto;

/**
 * Tipos de arma. {@code valorBd} es el texto que la versión original guardaba en la columna
 * {@code Armas.Tipo}; se conserva para que la base de datos existente siga siendo compatible.
 */
public enum TipoArma {

    ESPADA("Espada", "ESP", Texto.ARMA_ESPADA, Texto.ABR_ESPADA, "/graficos/ESPADA.png"),
    LANZA("Lanza", "LAN", Texto.ARMA_LANZA, Texto.ABR_LANZA, "/graficos/LANZA.png"),
    HACHA("Hacha", "HAC", Texto.ARMA_HACHA, Texto.ABR_HACHA, "/graficos/HACHA.png"),
    ARCO("Arco", "ARC", Texto.ARMA_ARCO, Texto.ABR_ARCO, "/graficos/ARCO.png"),
    ANIMA("Anima", "ANI", Texto.ARMA_ANIMA, Texto.ABR_ANIMA, "/graficos/ANIMA.png"),
    LUZ("Luz", "LUZ", Texto.ARMA_LUZ, Texto.ABR_LUZ, "/graficos/LUZ.png"),
    OSCURIDAD("Oscuridad", "OSC", Texto.ARMA_OSCURIDAD, Texto.ABR_OSCURIDAD, "/graficos/OSCURIDAD.png"),
    BASTON("Bastón", "BAS", Texto.ARMA_BASTON, Texto.ABR_BASTON, "/graficos/BASTON.png");

    public static final TipoArma[] VALORES = values();
    public static final int TOTAL = VALORES.length;

    private final String valorBd;
    private final String columna;
    private final Texto nombre;
    private final Texto abreviatura;
    private final String rutaIcono;

    TipoArma(String valorBd, String columna, Texto nombre, Texto abreviatura, String rutaIcono) {
        this.valorBd = valorBd;
        this.columna = columna;
        this.nombre = nombre;
        this.abreviatura = abreviatura;
        this.rutaIcono = rutaIcono;
    }

    public String valorBd() {
        return valorBd;
    }

    /** Columna del nivel de arma en las tablas Clases y Personajes. */
    public String columna() {
        return columna;
    }

    public Texto nombre() {
        return nombre;
    }

    public Texto abreviatura() {
        return abreviatura;
    }

    public String rutaIcono() {
        return rutaIcono;
    }

    /** Traduce el valor almacenado en la BD; devuelve {@link #ESPADA} si no se reconoce. */
    public static TipoArma desdeBd(String valor) {
        for (TipoArma tipo : VALORES) {
            if (tipo.valorBd.equalsIgnoreCase(valor)) {
                return tipo;
            }
        }
        return ESPADA;
    }
}
