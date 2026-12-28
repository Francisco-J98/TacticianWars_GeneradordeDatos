package com.tacticianwars.datos;

/** Error de acceso a datos sin comprobar, para no propagar {@link java.sql.SQLException} a la vista. */
public final class AccesoDatosException extends RuntimeException {

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
