package com.tacticianwars.vista;

import com.tacticianwars.util.Utilidades;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * Base común de los diálogos: modalidad, {@code DISPOSE_ON_CLOSE}, cierre con Escape y liberación de
 * listeners al cerrar.
 * <p>
 * En el original, VenModClase / VenModPersonaje / VenVerStats eran {@code JFrame} con
 * {@code HIDE_ON_CLOSE}: cada clic en «Ver estadísticas» creaba una ventana nueva que se ocultaba
 * pero nunca se liberaba (fuga de memoria y de recursos nativos), y cada clic en «Modificar»
 * añadía <i>otro</i> ActionListener al mismo botón, por lo que la actualización se ejecutaba N veces.
 */
abstract class DialogoBase extends JDialog {

    DialogoBase(Window padre, String titulo, ModalityType modalidad) {
        super(padre, titulo, modalidad);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setIconImages(Recursos.iconosVentana());
        Utilidades.atajo(getRootPane(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cerrar", this::cerrar);
    }

    /** Ajusta el tamaño al contenido, centra respecto al padre y muestra. */
    final void mostrar(JComponent contenido) {
        setContentPane(contenido);
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    final void cerrar() {
        Utilidades.desvincularListeners(getContentPane());
        getRootPane().getActionMap().clear();
        dispose();
    }
}
