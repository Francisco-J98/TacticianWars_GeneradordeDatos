package com.tacticianwars.vista;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Clase;
import com.tacticianwars.modelo.Estadistica;
import com.tacticianwars.modelo.TipoArma;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.util.Utilidades.EstiloBoton;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.util.ArrayList;
import java.util.List;

/** Pestaña «Clases»: formulario de alta + tabla. Solo presentación; la lógica está en el controlador. */
public final class PanelClases extends JPanel {

    private final JTextField nombre;
    private final EditorEstadisticas estadisticas;
    private final JSpinner constitucion = Utilidades.spinner(Clase.CON_MIN, Clase.CON_MIN, Clase.CON_MAX, 1);
    private final JSpinner movimiento = Utilidades.spinner(0, 0, Clase.MOV_MAX, 1);
    private final EditorArmas armas;
    private final JTextArea descripcion = Utilidades.areaTexto(3, 24);

    private final JButton agregar;
    private final JButton modificar;
    private final JButton borrar;

    private final ModeloTabla<Clase> modelo;
    private final JTable tabla;

    public PanelClases(Textos t) {
        super(new MigLayout("fill, insets 16, gap 12", "[][][grow, fill]", "[][grow, fill]"));

        nombre = Utilidades.campoTexto(16, t.get(Texto.NOMBRE));
        estadisticas = EditorEstadisticas.paraClase(t);
        armas = new EditorArmas(t);

        // --- Datos y estadísticas
        final JPanel datos = Utilidades.tarjeta(t.get(Texto.ESTADISTICAS), "insets 0, gap 8", "[right][grow, fill]");
        datos.add(Utilidades.etiqueta(t.get(Texto.NOMBRE)));
        datos.add(nombre, "wrap");
        datos.add(estadisticas, "span, wrap, gaptop 4");
        final JPanel conMov = new JPanel(new MigLayout("insets 0", "[]8[60!]24[]8[60!]"));
        conMov.setOpaque(false);
        conMov.add(Utilidades.etiqueta(t.get(Texto.CON)));
        conMov.add(constitucion, "growx");
        conMov.add(Utilidades.etiqueta(t.get(Texto.MOV)));
        conMov.add(movimiento, "growx");
        datos.add(conMov, "span, wrap, gaptop 4");
        add(datos, "aligny top");

        // --- Armas y descripción
        final JPanel armasYDesc = Utilidades.tarjeta(t.get(Texto.NIVELES_ARMA), "insets 0, gap 8, fillx", "[grow, fill]");
        armasYDesc.add(armas, "wrap");
        armasYDesc.add(Utilidades.etiquetaSecundaria(t.get(Texto.DESC_CLASE)), "gaptop 8, wrap");
        armasYDesc.add(Utilidades.scroll(descripcion), "h 70!, wrap");
        add(armasYDesc, "aligny top");

        // --- Acciones
        agregar = Utilidades.boton(t.get(Texto.AGREGAR), EstiloBoton.PRIMARIO);
        modificar = Utilidades.boton(t.get(Texto.MODIFICAR_CLASE), EstiloBoton.AVISO);
        borrar = Utilidades.boton(t.get(Texto.BORRAR_CLASE), EstiloBoton.PELIGRO);
        final JPanel acciones = Utilidades.tarjeta(null, "insets 0, gap 8, fillx", "[grow, fill][]");
        acciones.add(Utilidades.nota(t.get(Texto.MENSAJE_CLASES)), "w 120:220:, aligny top");
        acciones.add(new JLabel(Recursos.marth()), "spany 4, aligny bottom, wrap");
        acciones.add(agregar, "gaptop 8, wrap");
        acciones.add(modificar, "wrap");
        acciones.add(borrar, "wrap");
        add(acciones, "aligny top, wrap");

        // --- Tabla
        modelo = new ModeloTabla<>(columnas(t));
        tabla = Utilidades.tabla(modelo);
        Utilidades.anchoColumna(tabla, 0, 170);
        add(Utilidades.scroll(tabla), "span, grow");
    }

    private static List<ModeloTabla.Columna<Clase>> columnas(Textos t) {
        final List<ModeloTabla.Columna<Clase>> cols = new ArrayList<>(1 + Estadistica.TOTAL + 2 + TipoArma.TOTAL);
        cols.add(ModeloTabla.Columna.texto(t.get(Texto.CLASE), Clase::nombre));
        for (Estadistica e : Estadistica.VALORES) {
            cols.add(ModeloTabla.Columna.entero(t.get(e.texto()), c -> c.base().get(e)));
        }
        cols.add(ModeloTabla.Columna.entero(t.get(Texto.CON), Clase::constitucion));
        cols.add(ModeloTabla.Columna.entero(t.get(Texto.MOV), Clase::movimiento));
        for (TipoArma a : TipoArma.VALORES) {
            cols.add(ModeloTabla.Columna.entero(t.get(a.abreviatura()), c -> c.armas().get(a)));
        }
        return cols;
    }

    /** Lee el formulario. El nombre se devuelve recortado (puede estar vacío: lo valida el controlador). */
    public Clase leerFormulario() {
        return new Clase(Utilidades.limpiar(nombre.getText()), estadisticas.primera(), estadisticas.segunda(),
                Utilidades.valor(constitucion), Utilidades.valor(movimiento), armas.leer(),
                Utilidades.limpiar(descripcion.getText()));
    }

    public void limpiarFormulario() {
        nombre.setText("");
        descripcion.setText("");
        nombre.requestFocusInWindow();
    }

    public JButton botonAgregar() {
        return agregar;
    }

    public JButton botonModificar() {
        return modificar;
    }

    public JButton botonBorrar() {
        return borrar;
    }

    public ModeloTabla<Clase> modelo() {
        return modelo;
    }

    public JTable tabla() {
        return tabla;
    }
}
