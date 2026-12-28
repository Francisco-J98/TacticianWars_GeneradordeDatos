package com.tacticianwars.app;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.util.Utilidades;

/**
 * Comprobación «¿Eres humano?» al arrancar, con el mismo flujo que la versión original pero sin
 * triplicar el código por idioma (antes había un bloque {@code switch} casi idéntico por idioma).
 */
final class VerificadorAcceso {

    private VerificadorAcceso() {
        throw new AssertionError("Clase de utilidades");
    }

    /** Devuelve {@code true} si el usuario supera la verificación. Debe llamarse en el EDT. */
    static boolean verificar(Textos t) {
        final String titulo = t.get(Texto.TITULO_APP);
        final String frase = t.get(Texto.FRASE_HUMANO);
        final String respuesta = Utilidades.pedirTexto(null, titulo, t.formato(Texto.PEDIR_FRASE, frase));
        if (respuesta == null) {
            Utilidades.aviso(null, titulo, t.get(Texto.INTRUSO));
            return false;
        }
        if (!frase.equals(respuesta.strip())) {
            Utilidades.error(null, titulo, t.get(Texto.CONTRASENA_INCORRECTA));
            return false;
        }
        if (!Utilidades.confirmar(null, t.get(Texto.ULTIMO_PASO), t.get(Texto.SEGURO))) {
            Utilidades.aviso(null, titulo, t.get(Texto.CIERRE_SEGURIDAD));
            return false;
        }
        Utilidades.info(null, titulo, t.get(Texto.BIENVENIDO));
        return true;
    }
}
