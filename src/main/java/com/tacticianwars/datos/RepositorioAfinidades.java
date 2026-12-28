package com.tacticianwars.datos;

import com.tacticianwars.modelo.Promocion;

import java.util.List;

/** Operaciones de la pestaña AFINIDADES Y PROMOCIONES (antes {@code OperMIB4} y {@code OperMIB5}). */
public final class RepositorioAfinidades {

    private static final BaseDatos.Mapeador<String> MAPEADOR_AFINIDAD = rs -> Mapeo.texto(rs, "NombreA");
    private static final BaseDatos.Mapeador<Promocion> MAPEADOR_PROMOCION = rs -> new Promocion(
            Mapeo.texto(rs, "Basica"),
            Mapeo.texto(rs, "Promocionada"));

    private final BaseDatos bd;

    public RepositorioAfinidades(BaseDatos bd) {
        this.bd = bd;
    }

    public List<String> listarAfinidades() {
        return bd.consultar(Sql.AFINIDADES_LISTAR, MAPEADOR_AFINIDAD);
    }

    public void insertarAfinidad(String nombre) {
        bd.actualizar(Sql.AFINIDADES_INSERTAR, ps -> ps.setString(1, nombre));
    }

    /** Borra la afinidad y los personajes que la tienen, de forma atómica. */
    public void eliminarAfinidad(String nombre) {
        bd.transaccion(cx -> {
            BaseDatos.ejecutar(cx, Sql.PERSONAJES_BORRAR_POR_AFINIDAD, ps -> ps.setString(1, nombre));
            BaseDatos.ejecutar(cx, Sql.AFINIDADES_BORRAR, ps -> ps.setString(1, nombre));
        });
    }

    public List<Promocion> listarPromociones() {
        return bd.consultar(Sql.PROMOCIONES_LISTAR, MAPEADOR_PROMOCION);
    }

    public void insertarPromocion(Promocion p) {
        bd.actualizar(Sql.PROMOCIONES_INSERTAR, ps -> {
            ps.setString(1, p.basica());
            ps.setString(2, p.promocionada());
        });
    }

    public void eliminarPromocion(String basica) {
        bd.actualizar(Sql.PROMOCIONES_BORRAR, ps -> ps.setString(1, basica));
    }
}
