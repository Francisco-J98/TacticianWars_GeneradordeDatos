package com.tacticianwars.datos;

import com.tacticianwars.modelo.Arma;
import com.tacticianwars.modelo.Objeto;
import com.tacticianwars.modelo.RangoArma;
import com.tacticianwars.modelo.TipoArma;

import java.util.List;

/** Operaciones de la pestaña OBJETOS Y ARMAS (antes {@code OperMIB3}). */
public final class RepositorioUtiles {

    private static final BaseDatos.Mapeador<Objeto> MAPEADOR_OBJETO = rs -> new Objeto(
            Mapeo.texto(rs, "NombreO"),
            rs.getInt("Usos"),
            rs.getInt("PrUso"));

    private static final BaseDatos.Mapeador<Arma> MAPEADOR_ARMA = rs -> new Arma(
            Mapeo.texto(rs, "NombreAr"),
            rs.getInt("Usos"),
            rs.getInt("PrUso"),
            TipoArma.desdeBd(rs.getString("Tipo")),
            RangoArma.desdeBd(rs.getString("Rango")),
            rs.getInt("Golpe"),
            rs.getInt("Daño"),
            rs.getInt("Crit"),
            rs.getInt("Alcance"));

    private final BaseDatos bd;

    public RepositorioUtiles(BaseDatos bd) {
        this.bd = bd;
    }

    public List<Objeto> listarObjetos() {
        return bd.consultar(Sql.OBJETOS_LISTAR, MAPEADOR_OBJETO);
    }

    public List<Arma> listarArmas() {
        return bd.consultar(Sql.ARMAS_LISTAR, MAPEADOR_ARMA);
    }

    public void insertar(Objeto o) {
        bd.actualizar(Sql.OBJETOS_INSERTAR, ps -> {
            ps.setString(1, o.nombre());
            ps.setInt(2, o.usos());
            ps.setInt(3, o.precioUso());
            ps.setInt(4, o.precio());
        });
    }

    public void insertar(Arma a) {
        bd.actualizar(Sql.ARMAS_INSERTAR, ps -> {
            ps.setString(1, a.nombre());
            ps.setInt(2, a.usos());
            ps.setInt(3, a.precioUso());
            ps.setInt(4, a.precio());
            ps.setString(5, a.tipo().valorBd());
            ps.setString(6, a.rango().name());
            ps.setInt(7, a.golpe());
            ps.setInt(8, a.danio());
            ps.setInt(9, a.critico());
            ps.setInt(10, a.alcance());
        });
    }

    public void eliminarObjeto(String nombre) {
        bd.actualizar(Sql.OBJETOS_BORRAR, ps -> ps.setString(1, nombre));
    }

    public void eliminarArma(String nombre) {
        bd.actualizar(Sql.ARMAS_BORRAR, ps -> ps.setString(1, nombre));
    }
}
