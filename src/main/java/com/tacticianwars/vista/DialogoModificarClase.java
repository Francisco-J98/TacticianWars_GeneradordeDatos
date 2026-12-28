package com.tacticianwars.vista;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Clase;
import com.tacticianwars.modelo.Estadistica;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.util.Utilidades.EstiloBoton;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import java.awt.Window;
import java.util.Optional;

/**
 * Diálogo modal para modificar una clase. Se abre <b>precargado</b> con los valores actuales (en el
 * original todos los spinners empezaban a 0, y al pulsar «Actualizar» se violaban los CHECK de la BD).
 */
public final class DialogoModificarClase extends DialogoBase {

    private final Textos textos;
    private final Clase original;
    private final EditorEstadisticas estadisticas;
    private final EditorArmas armas;
    private final JSpinner constitucion = Utilidades.spinner(Clase.CON_MIN, Clase.CON_MIN, Clase.CON_MAX, 1);
    private final JSpinner movimiento = Utilidades.spinner(0, 0, Clase.MOV_MAX, 1);
    private final JTextArea descripcion = Utilidades.areaTexto(3, 30);
    private final JLabel error = new JLabel(" ");
    private Clase resultado;

    private DialogoModificarClase(Window padre, Textos t, Clase clase) {
        super(padre, t.get(Texto.TITULO_MOD_CLASE) + " · " + clase.nombre(), ModalityType.APPLICATION_MODAL);
        this.textos = t;
        this.original = clase;
        estadisticas = EditorEstadisticas.paraClase(t);
        armas = new EditorArmas(t);
        estadisticas.cargar(clase.base(), clase.maximo());
        armas.cargar(clase.armas());
        Utilidades.fijar(constitucion, clase.constitucion());
        Utilidades.fijar(movimiento, clase.movimiento());
        descripcion.setText(clase.descripcion());
        error.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "foreground: $Actions.Red");

        final JButton actualizar = Utilidades.boton(t.get(Texto.ACTUALIZAR), EstiloBoton.PRIMARIO, e -> aceptar());
        final JButton cancelar = Utilidades.boton(t.get(Texto.CANCELAR), EstiloBoton.NEUTRO, e -> cerrar());
        getRootPane().setDefaultButton(actualizar);

        final JPanel conMov = new JPanel(new MigLayout("insets 0", "[]8[60!]24[]8[60!]"));
        conMov.add(Utilidades.etiqueta(t.get(Texto.CON)));
        conMov.add(constitucion, "growx");
        conMov.add(Utilidades.etiqueta(t.get(Texto.MOV)));
        conMov.add(movimiento, "growx");

        final JPanel raiz = new JPanel(new MigLayout("insets 20, gap 12", "[][grow, fill]"));
        raiz.add(Utilidades.titulo(clase.nombre(), "h2"), "span, wrap");
        raiz.add(estadisticas, "aligny top");
        raiz.add(armas, "aligny top, wrap");
        raiz.add(conMov, "span, wrap");
        raiz.add(Utilidades.etiquetaSecundaria(t.get(Texto.DESC_CLASE)), "span, wrap");
        raiz.add(Utilidades.scroll(descripcion), "span, growx, h 70!, wrap");
        raiz.add(error, "span, wrap");
        raiz.add(cancelar, "span, split 2, tag cancel");
        raiz.add(actualizar, "tag ok");
        mostrar(raiz);
    }

    private void aceptar() {
        final Clase nueva = new Clase(original.nombre(), estadisticas.primera(), estadisticas.segunda(),
                Utilidades.valor(constitucion), Utilidades.valor(movimiento), armas.leer(),
                Utilidades.limpiar(descripcion.getText()));
        final Estadistica invalida = nueva.primeraMaximoInvalido();
        if (invalida != null) {
            error.setText(textos.formato(Texto.MAX_MENOR_BASE, textos.get(invalida.texto())));
            return;
        }
        resultado = nueva;
        cerrar();
    }

    /** Muestra el diálogo y devuelve la clase modificada, o vacío si se cancela. */
    public static Optional<Clase> editar(Window padre, Textos textos, Clase clase) {
        return Optional.ofNullable(new DialogoModificarClase(padre, textos, clase).resultado);
    }
}
