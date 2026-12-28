package com.tacticianwars.vista;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Personaje;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.util.Utilidades.EstiloBoton;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import java.awt.Window;
import java.util.Optional;

/** Diálogo modal para modificar nivel, estadísticas y crecimientos de un personaje (precargado). */
public final class DialogoModificarPersonaje extends DialogoBase {

    private final Personaje original;
    private final EditorEstadisticas estadisticas;
    private final JSpinner nivel = Utilidades.spinner(Personaje.NIVEL_MIN, Personaje.NIVEL_MIN, Personaje.NIVEL_MAX, 1);
    private Personaje resultado;

    private DialogoModificarPersonaje(Window padre, Textos t, Personaje personaje) {
        super(padre, t.get(Texto.TITULO_MOD_PERSONAJE) + " · " + personaje.nombre(), ModalityType.APPLICATION_MODAL);
        this.original = personaje;
        estadisticas = EditorEstadisticas.paraPersonaje(t);
        estadisticas.cargar(personaje.base(), personaje.crecimiento());
        Utilidades.fijar(nivel, personaje.nivel());

        final JButton actualizar = Utilidades.boton(t.get(Texto.ACTUALIZAR), EstiloBoton.PRIMARIO, e -> aceptar());
        final JButton cancelar = Utilidades.boton(t.get(Texto.CANCELAR), EstiloBoton.NEUTRO, e -> cerrar());
        getRootPane().setDefaultButton(actualizar);

        final JPanel raiz = new JPanel(new MigLayout("insets 20, gap 12", "[grow, fill]"));
        raiz.add(Utilidades.titulo(personaje.nombre(), "h2"), "split 3");
        raiz.add(Utilidades.etiqueta(t.get(Texto.NIVEL)), "gapleft push");
        raiz.add(nivel, "w 70!, wrap");
        raiz.add(estadisticas, "wrap");
        raiz.add(cancelar, "split 2, tag cancel");
        raiz.add(actualizar, "tag ok");
        mostrar(raiz);
    }

    private void aceptar() {
        resultado = original.conProgreso(Utilidades.valor(nivel), estadisticas.primera(), estadisticas.segunda());
        cerrar();
    }

    /** Muestra el diálogo y devuelve el personaje modificado, o vacío si se cancela. */
    public static Optional<Personaje> editar(Window padre, Textos textos, Personaje personaje) {
        return Optional.ofNullable(new DialogoModificarPersonaje(padre, textos, personaje).resultado);
    }
}
