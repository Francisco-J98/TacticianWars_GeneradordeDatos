package com.tacticianwars.datos;

import com.tacticianwars.modelo.Estadistica;
import com.tacticianwars.modelo.NivelesArma;
import com.tacticianwars.modelo.Stats;
import com.tacticianwars.modelo.TipoArma;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Conversión entre filas JDBC y bloques del modelo, compartida por todos los repositorios.
 * <p>
 * Vive en la capa de datos (y no en {@code Utilidades}) porque depende del modelo de dominio:
 * así {@code Utilidades} sigue siendo genérica y reutilizable. Sustituye a las ~150 líneas de
 * {@code ps.setInt(n, X.getY())} copiadas en OperMIB, OperMIB2 e Inicializador.
 */
final class Mapeo {

    private Mapeo() {
        throw new AssertionError("Clase de utilidades");
    }

    static Stats leerStats(ResultSet rs, String[] columnas) throws SQLException {
        return new Stats(
                rs.getInt(columnas[Estadistica.PV.ordinal()]),
                rs.getInt(columnas[Estadistica.ATA.ordinal()]),
                rs.getInt(columnas[Estadistica.MAG.ordinal()]),
                rs.getInt(columnas[Estadistica.HAB.ordinal()]),
                rs.getInt(columnas[Estadistica.VEL.ordinal()]),
                rs.getInt(columnas[Estadistica.SUE.ordinal()]),
                rs.getInt(columnas[Estadistica.DEF.ordinal()]),
                rs.getInt(columnas[Estadistica.RES.ordinal()]));
    }

    static NivelesArma leerArmas(ResultSet rs) throws SQLException {
        final String[] c = Sql.COL_ARMAS;
        return new NivelesArma(
                rs.getInt(c[TipoArma.ESPADA.ordinal()]),
                rs.getInt(c[TipoArma.LANZA.ordinal()]),
                rs.getInt(c[TipoArma.HACHA.ordinal()]),
                rs.getInt(c[TipoArma.ARCO.ordinal()]),
                rs.getInt(c[TipoArma.ANIMA.ordinal()]),
                rs.getInt(c[TipoArma.LUZ.ordinal()]),
                rs.getInt(c[TipoArma.OSCURIDAD.ordinal()]),
                rs.getInt(c[TipoArma.BASTON.ordinal()]));
    }

    /** Vincula las 8 estadísticas a partir de {@code indice}; devuelve el siguiente índice libre. */
    static int vincular(PreparedStatement ps, int indice, Stats stats) throws SQLException {
        for (Estadistica e : Estadistica.VALORES) {
            ps.setInt(indice++, stats.get(e));
        }
        return indice;
    }

    /** Vincula los 8 niveles de arma a partir de {@code indice}; devuelve el siguiente índice libre. */
    static int vincular(PreparedStatement ps, int indice, NivelesArma armas) throws SQLException {
        for (TipoArma t : TipoArma.VALORES) {
            ps.setInt(indice++, armas.get(t));
        }
        return indice;
    }

    /** Texto nunca nulo (las columnas VARCHAR antiguas pueden contener NULL). */
    static String texto(ResultSet rs, String columna) throws SQLException {
        final String valor = rs.getString(columna);
        return valor == null ? "" : valor;
    }
}
