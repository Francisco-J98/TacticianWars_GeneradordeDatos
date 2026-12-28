package com.tacticianwars.datos;

import com.tacticianwars.modelo.Personaje;
import com.tacticianwars.modelo.Sexo;

import java.util.List;

/** Operaciones de la pestaña PERSONAJES (antes {@code OperMIB2}). */
public final class RepositorioPersonajes {

    private static final String LORD_SI = "S";
    private static final String LORD_NO = "N";

    private static final BaseDatos.Mapeador<Personaje> MAPEADOR = rs -> new Personaje(
            Mapeo.texto(rs, "NombreP"),
            Sexo.desdeCodigo(rs.getString("SEXO")),
            Mapeo.texto(rs, "CLASE"),
            rs.getInt("NIVEL"),
            Mapeo.leerStats(rs, Sql.COL_BASE_PERSONAJE),
            Mapeo.leerStats(rs, Sql.COL_CRECIMIENTO_PERSONAJE),
            Mapeo.texto(rs, "AFINIDAD"),
            LORD_SI.equalsIgnoreCase(rs.getString("LORD")),
            Mapeo.leerArmas(rs),
            Mapeo.texto(rs, "Descripcion"));

    private final BaseDatos bd;

    public RepositorioPersonajes(BaseDatos bd) {
        this.bd = bd;
    }

    public List<Personaje> listar() {
        return bd.consultar(Sql.PERSONAJES_LISTAR, MAPEADOR);
    }

    public void insertar(Personaje p) {
        bd.actualizar(Sql.PERSONAJES_INSERTAR, ps -> {
            int i = 1;
            ps.setString(i++, p.nombre());
            ps.setString(i++, p.sexo().codigo());
            ps.setString(i++, p.clase());
            ps.setInt(i++, p.nivel());
            i = Mapeo.vincular(ps, i, p.base());
            ps.setString(i++, p.afinidad());
            i = Mapeo.vincular(ps, i, p.crecimiento());
            ps.setString(i++, p.lord() ? LORD_SI : LORD_NO);
            ps.setInt(i++, p.valoracion());
            i = Mapeo.vincular(ps, i, p.armas());
            ps.setString(i, p.descripcion());
        });
    }

    /** Actualiza nivel, estadísticas, crecimientos y recalcula la valoración. */
    public void actualizar(Personaje p) {
        bd.actualizar(Sql.PERSONAJES_ACTUALIZAR, ps -> {
            int i = 1;
            ps.setInt(i++, p.nivel());
            i = Mapeo.vincular(ps, i, p.base());
            i = Mapeo.vincular(ps, i, p.crecimiento());
            ps.setInt(i++, p.valoracion());
            ps.setString(i, p.nombre());
        });
    }

    public void eliminar(String nombre) {
        bd.actualizar(Sql.PERSONAJES_BORRAR, ps -> ps.setString(1, nombre));
    }
}
