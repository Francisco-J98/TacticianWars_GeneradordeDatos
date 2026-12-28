package com.tacticianwars;

import com.tacticianwars.app.Aplicacion;
import com.tacticianwars.config.GestorPreferencias;
import com.tacticianwars.config.Preferencias;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada.
 * <p>
 * Propiedades del sistema opcionales:
 * <ul>
 *   <li>{@code -Dtw.bd=ruta/TacticianWars.db}: fichero de base de datos (por defecto
 *       {@code TacticianWars.db} en el directorio de trabajo, igual que el original).</li>
 *   <li>{@code -Dtw.sinVerificacion=true}: omite la pregunta «Soy un Ser Humano» (útil al desarrollar).</li>
 * </ul>
 */
public final class Principal {

    private Principal() {
        throw new AssertionError("Clase de arranque");
    }

    public static void main(String[] args) {
        final GestorPreferencias gestor = GestorPreferencias.porDefecto();
        final Preferencias preferencias = gestor.cargar();
        final String url = "jdbc:sqlite:" + System.getProperty("tw.bd", "TacticianWars.db");
        final boolean verificar = !Boolean.getBoolean("tw.sinVerificacion");
        // Toda la UI se crea en el EDT (el original la creaba en el hilo main).
        SwingUtilities.invokeLater(() -> new Aplicacion(gestor, preferencias, url).arrancar(verificar));
    }
}
