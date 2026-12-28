package com.tacticianwars.modelo;

import java.util.Objects;

/**
 * Personaje jugable. Inmutable: reemplaza a la antigua clase {@code Mixto}, cuyo estado estático
 * global provocaba errores (p. ej. el sexo del personaje anterior se arrastraba al siguiente).
 *
 * @param crecimiento porcentaje de crecimiento por estadística (0-100)
 */
public record Personaje(String nombre, Sexo sexo, String clase, int nivel, Stats base, Stats crecimiento,
                        String afinidad, boolean lord, NivelesArma armas, String descripcion) {

    public static final int NIVEL_MIN = 1;
    public static final int NIVEL_MAX = 20;
    public static final int CRECIMIENTO_MAX = 100;

    public Personaje {
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(sexo, "sexo");
        Objects.requireNonNull(clase, "clase");
        Objects.requireNonNull(base, "base");
        Objects.requireNonNull(crecimiento, "crecimiento");
        Objects.requireNonNull(armas, "armas");
        afinidad = afinidad == null ? "" : afinidad;
        descripcion = descripcion == null ? "" : descripcion;
    }

    /** Valoración del personaje: suma de sus estadísticas base (columna {@code VALORACION}). */
    public int valoracion() {
        return base.total();
    }

    public Personaje conProgreso(int nuevoNivel, Stats nuevaBase, Stats nuevoCrecimiento) {
        return new Personaje(nombre, sexo, clase, nuevoNivel, nuevaBase, nuevoCrecimiento,
                afinidad, lord, armas, descripcion);
    }
}
