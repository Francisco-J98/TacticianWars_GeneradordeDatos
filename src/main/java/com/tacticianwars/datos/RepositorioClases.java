package com.tacticianwars.datos;

import com.tacticianwars.modelo.Clase;

import java.util.List;
import java.util.Optional;

/** Operaciones de la pestaña CLASES (antes {@code OperMIB}). */
public final class RepositorioClases {

    private static final BaseDatos.Mapeador<Clase> MAPEADOR = rs -> new Clase(
            Mapeo.texto(rs, "NombreC"),
            Mapeo.leerStats(rs, Sql.COL_BASE_CLASE),
            Mapeo.leerStats(rs, Sql.COL_MAXIMO_CLASE),
            rs.getInt("CON"),
            rs.getInt("MOV"),
            Mapeo.leerArmas(rs),
            Mapeo.texto(rs, "Descripcion"));

    private final BaseDatos bd;

    public RepositorioClases(BaseDatos bd) {
        this.bd = bd;
    }

    public List<Clase> listar() {
        return bd.consultar(Sql.CLASES_LISTAR, MAPEADOR);
    }

    public Optional<Clase> buscar(String nombre) {
        final List<Clase> filas = bd.consultar(Sql.CLASES_BUSCAR, ps -> ps.setString(1, nombre), MAPEADOR);
        return filas.isEmpty() ? Optional.empty() : Optional.of(filas.getFirst());
    }

    public void insertar(Clase c) {
        bd.actualizar(Sql.CLASES_INSERTAR, ps -> {
            int i = 1;
            ps.setString(i++, c.nombre());
            i = Mapeo.vincular(ps, i, c.base());
            i = Mapeo.vincular(ps, i, c.maximo());
            ps.setInt(i++, c.constitucion());
            ps.setInt(i++, c.movimiento());
            i = Mapeo.vincular(ps, i, c.armas());
            ps.setString(i, c.descripcion());
        });
    }

    public void actualizar(Clase c) {
        bd.actualizar(Sql.CLASES_ACTUALIZAR, ps -> {
            int i = Mapeo.vincular(ps, 1, c.base());
            i = Mapeo.vincular(ps, i, c.maximo());
            ps.setInt(i++, c.constitucion());
            ps.setInt(i++, c.movimiento());
            i = Mapeo.vincular(ps, i, c.armas());
            ps.setString(i++, c.descripcion());
            ps.setString(i, c.nombre());
        });
    }

    /** Borra la clase, sus personajes y sus ramas de promoción en una única transacción. */
    public void eliminar(String nombre) {
        bd.transaccion(cx -> {
            BaseDatos.ejecutar(cx, Sql.PERSONAJES_BORRAR_POR_CLASE, ps -> ps.setString(1, nombre));
            BaseDatos.ejecutar(cx, Sql.PROMOCIONES_BORRAR_POR_CLASE, ps -> {
                ps.setString(1, nombre);
                ps.setString(2, nombre);
            });
            BaseDatos.ejecutar(cx, Sql.CLASES_BORRAR, ps -> ps.setString(1, nombre));
        });
    }
}
