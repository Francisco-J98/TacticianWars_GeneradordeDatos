package com.tacticianwars.modelo;

import java.util.function.ToIntFunction;

/** Nivel (0-251) en cada uno de los ocho tipos de arma, en primitivas inmutables. */
public record NivelesArma(int espada, int lanza, int hacha, int arco,
                          int anima, int luz, int oscuridad, int baston) {

    public static final int MAXIMO = 251;
    public static final NivelesArma CERO = new NivelesArma(0, 0, 0, 0, 0, 0, 0, 0);

    public int get(TipoArma tipo) {
        return switch (tipo) {
            case ESPADA -> espada;
            case LANZA -> lanza;
            case HACHA -> hacha;
            case ARCO -> arco;
            case ANIMA -> anima;
            case LUZ -> luz;
            case OSCURIDAD -> oscuridad;
            case BASTON -> baston;
        };
    }

    public static NivelesArma desde(ToIntFunction<TipoArma> fuente) {
        return new NivelesArma(
                fuente.applyAsInt(TipoArma.ESPADA),
                fuente.applyAsInt(TipoArma.LANZA),
                fuente.applyAsInt(TipoArma.HACHA),
                fuente.applyAsInt(TipoArma.ARCO),
                fuente.applyAsInt(TipoArma.ANIMA),
                fuente.applyAsInt(TipoArma.LUZ),
                fuente.applyAsInt(TipoArma.OSCURIDAD),
                fuente.applyAsInt(TipoArma.BASTON));
    }
}
