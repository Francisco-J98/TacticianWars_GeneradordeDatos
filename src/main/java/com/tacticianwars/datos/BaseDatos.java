package com.tacticianwars.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Punto único de acceso a SQLite.
 * <p>
 * Cambios respecto al original:
 * <ul>
 *   <li>Una sola conexión durante toda la vida de la aplicación (antes se abría y cerraba una
 *       conexión en cada operación, y se quedaba abierta si saltaba una excepción).</li>
 *   <li>Todos los {@link PreparedStatement}/{@link ResultSet} se cierran con try-with-resources.</li>
 *   <li>Acceso serializado con {@link ReentrantLock}: es seguro desde hilos virtuales y, a diferencia
 *       de {@code synchronized}, no «ancla» el hilo virtual a su hilo portador en JDK 21.</li>
 * </ul>
 */
public final class BaseDatos implements AutoCloseable {

    /** Rellena los parámetros de una sentencia. */
    @FunctionalInterface
    public interface Vinculador {
        Vinculador NINGUNO = ps -> { };

        void vincular(PreparedStatement ps) throws SQLException;
    }

    /** Convierte la fila actual de un {@link ResultSet} en un objeto del modelo. */
    @FunctionalInterface
    public interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    /** Bloque de trabajo que se ejecuta dentro de una transacción. */
    @FunctionalInterface
    public interface Transaccion {
        void ejecutar(Connection conexion) throws SQLException;
    }

    private static final int CAPACIDAD_INICIAL_LISTAS = 64;

    private final Connection conexion;
    private final ReentrantLock cerrojo = new ReentrantLock();

    private BaseDatos(Connection conexion) {
        this.conexion = conexion;
    }

    /** Abre (o crea) la base de datos y garantiza que existe el esquema completo. */
    public static BaseDatos abrir(String urlJdbc) {
        try {
            final Connection conexion = DriverManager.getConnection(urlJdbc);
            final BaseDatos bd = new BaseDatos(conexion);
            bd.crearEsquema();
            return bd;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo abrir " + urlJdbc, e);
        }
    }

    private void crearEsquema() throws SQLException {
        try (Statement st = conexion.createStatement()) {
            for (String ddl : Sql.ESQUEMA) {
                st.executeUpdate(ddl);
            }
        }
    }

    /** Ejecuta una consulta y devuelve todas las filas mapeadas. */
    public <T> List<T> consultar(String sql, Vinculador vinculador, Mapeador<T> mapeador) {
        cerrojo.lock();
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            vinculador.vincular(ps);
            try (ResultSet rs = ps.executeQuery()) {
                final List<T> filas = new ArrayList<>(CAPACIDAD_INICIAL_LISTAS);
                while (rs.next()) {
                    filas.add(mapeador.mapear(rs));
                }
                return filas;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException(sql, e);
        } finally {
            cerrojo.unlock();
        }
    }

    public <T> List<T> consultar(String sql, Mapeador<T> mapeador) {
        return consultar(sql, Vinculador.NINGUNO, mapeador);
    }

    /** Ejecuta un INSERT/UPDATE/DELETE y devuelve el número de filas afectadas. */
    public int actualizar(String sql, Vinculador vinculador) {
        cerrojo.lock();
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            vinculador.vincular(ps);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException(sql, e);
        } finally {
            cerrojo.unlock();
        }
    }

    /**
     * Ejecuta varias sentencias de forma atómica. El borrado en cascada del original (personajes y
     * después la clase) podía quedar a medias si fallaba la segunda sentencia.
     */
    public void transaccion(Transaccion trabajo) {
        cerrojo.lock();
        try {
            conexion.setAutoCommit(false);
            try {
                trabajo.ejecutar(conexion);
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("transacción", e);
        } finally {
            cerrojo.unlock();
        }
    }

    /** Ejecuta una sentencia parametrizada dentro de una transacción en curso. */
    public static int ejecutar(Connection conexion, String sql, Vinculador vinculador) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            vinculador.vincular(ps);
            return ps.executeUpdate();
        }
    }

    @Override
    public void close() {
        cerrojo.lock();
        try {
            conexion.close();
        } catch (SQLException e) {
            throw new AccesoDatosException("cierre", e);
        } finally {
            cerrojo.unlock();
        }
    }
}
