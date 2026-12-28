package com.tacticianwars.vista;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Estadistica;
import com.tacticianwars.modelo.Personaje;
import com.tacticianwars.modelo.Sexo;
import com.tacticianwars.modelo.TipoArma;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.util.Utilidades.EstiloBoton;
import net.miginfocom.swing.MigLayout;

import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.util.ArrayList;
import java.util.List;

/** Pestaña «Personajes»: formulario de alta + tabla. */
public final class PanelPersonajes extends JPanel {

    private final JTextField nombre;
    private final JSpinner nivel = Utilidades.spinner(Personaje.NIVEL_MIN, Personaje.NIVEL_MIN, Personaje.NIVEL_MAX, 1);
    private final JRadioButton hombre;
    private final JRadioButton mujer;
    /** El ButtonGroup sustituye al MouseListener que (des)marcaba los radios a mano. */
    private final ButtonGroup grupoSexo = new ButtonGroup();
    private final JCheckBox lord;
    private final DefaultComboBoxModel<String> modeloClases = new DefaultComboBoxModel<>();
    private final DefaultComboBoxModel<String> modeloAfinidades = new DefaultComboBoxModel<>();
    private final EditorEstadisticas estadisticas;
    private final EditorArmas armas;
    private final JTextArea descripcion = Utilidades.areaTexto(3, 24);

    private final JButton agregar;
    private final JButton modificar;
    private final JButton borrar;
    private final JButton verEstadisticas;

    private final ModeloTabla<Personaje> modelo;
    private final JTable tabla;

    public PanelPersonajes(Textos t) {
        super(new MigLayout("fill, insets 16, gap 12", "[][][grow, fill]", "[][grow, fill]"));

        nombre = Utilidades.campoTexto(14, t.get(Texto.NOMBRE));
        hombre = new JRadioButton(t.get(Texto.HOMBRE));
        mujer = new JRadioButton(t.get(Texto.MUJER));
        grupoSexo.add(hombre);
        grupoSexo.add(mujer);
        lord = new JCheckBox(t.get(Texto.LORD));
        estadisticas = EditorEstadisticas.paraPersonaje(t);
        armas = new EditorArmas(t);

        // --- Datos generales y descripción
        final JPanel datos = Utilidades.tarjeta(t.get(Texto.TAB_PERSONAJES), "insets 0, gap 8", "[right][grow, fill]");
        datos.add(Utilidades.etiqueta(t.get(Texto.NOMBRE)));
        datos.add(nombre, "wrap");
        datos.add(Utilidades.etiqueta(t.get(Texto.NIVEL)));
        datos.add(nivel, "w 70!, growx 0, wrap");
        datos.add(Utilidades.etiqueta(t.get(Texto.SEXO)));
        datos.add(Utilidades.fila(hombre, mujer), "wrap");
        datos.add(Utilidades.etiqueta(""));
        datos.add(lord, "wrap");
        datos.add(Utilidades.etiqueta(t.get(Texto.CLASE)));
        datos.add(new JComboBox<>(modeloClases), "w 140:180:, wrap");
        datos.add(Utilidades.etiqueta(t.get(Texto.AFINIDAD)));
        datos.add(new JComboBox<>(modeloAfinidades), "w 140:180:, wrap");
        datos.add(Utilidades.etiquetaSecundaria(t.get(Texto.DESC_PERSONAJE)), "span, alignx left, gaptop 8, wrap");
        datos.add(Utilidades.scroll(descripcion), "span, growx, h 60!, wrap");
        add(datos, "aligny top");

        // --- Estadísticas y armas
        final JPanel stats = Utilidades.tarjeta(t.get(Texto.ESTADISTICAS), "insets 0, gap 8", "[]");
        stats.add(estadisticas, "wrap");
        stats.add(Utilidades.titulo(t.get(Texto.NIVELES_ARMA), "h4"), "gaptop 12, wrap");
        stats.add(armas, "wrap");
        add(stats, "aligny top");

        // --- Acciones
        agregar = Utilidades.boton(t.get(Texto.AGREGAR), EstiloBoton.PRIMARIO);
        modificar = Utilidades.boton(t.get(Texto.MODIFICAR_PERSONAJE), EstiloBoton.AVISO);
        borrar = Utilidades.boton(t.get(Texto.BORRAR_PERSONAJE), EstiloBoton.PELIGRO);
        verEstadisticas = Utilidades.boton(t.get(Texto.VER_ESTADISTICAS), EstiloBoton.NEUTRO);
        final JPanel acciones = Utilidades.tarjeta(null, "insets 0, gap 8, fillx", "[grow, fill][]");
        acciones.add(Utilidades.nota(t.get(Texto.MENSAJE_PERSONAJES)), "w 100:200:, aligny top");
        acciones.add(new JLabel(Recursos.cain()), "spany 5, aligny bottom, wrap");
        acciones.add(agregar, "gaptop 8, wrap");
        acciones.add(modificar, "wrap");
        acciones.add(borrar, "wrap");
        acciones.add(verEstadisticas, "wrap");
        add(acciones, "aligny top, wrap");

        // --- Tabla
        modelo = new ModeloTabla<>(columnas(t));
        tabla = Utilidades.tabla(modelo);
        Utilidades.anchoColumna(tabla, 0, 150);
        Utilidades.anchoColumna(tabla, 1, 130);
        Utilidades.anchoColumna(tabla, 3 + Estadistica.TOTAL, 110);
        Utilidades.anchoColumna(tabla, 4 + Estadistica.TOTAL, 90);
        add(Utilidades.scroll(tabla), "span, grow");
    }

    private static List<ModeloTabla.Columna<Personaje>> columnas(Textos t) {
        final List<ModeloTabla.Columna<Personaje>> cols = new ArrayList<>(3 + Estadistica.TOTAL + 3 + TipoArma.TOTAL);
        cols.add(ModeloTabla.Columna.texto(t.get(Texto.NOMBRE), Personaje::nombre));
        cols.add(ModeloTabla.Columna.texto(t.get(Texto.CLASE), Personaje::clase));
        cols.add(ModeloTabla.Columna.entero(t.get(Texto.NIVEL), Personaje::nivel));
        for (Estadistica e : Estadistica.VALORES) {
            cols.add(ModeloTabla.Columna.entero(t.get(e.texto()), p -> p.base().get(e)));
        }
        cols.add(ModeloTabla.Columna.texto(t.get(Texto.AFINIDAD), Personaje::afinidad));
        final String textoHombre = t.get(Texto.HOMBRE);
        final String textoMujer = t.get(Texto.MUJER);
        cols.add(ModeloTabla.Columna.texto(t.get(Texto.SEXO),
                p -> p.sexo() == Sexo.MASCULINO ? textoHombre : textoMujer));
        cols.add(new ModeloTabla.Columna<>(t.get(Texto.LORD), Boolean.class, Personaje::lord));
        for (TipoArma a : TipoArma.VALORES) {
            cols.add(ModeloTabla.Columna.entero(t.get(a.abreviatura()), p -> p.armas().get(a)));
        }
        return cols;
    }

    // ------------------------------------------------------------------ lectura del formulario

    public String nombre() {
        return Utilidades.limpiar(nombre.getText());
    }

    /** Sexo marcado o {@code null} si no se ha elegido. */
    public Sexo sexo() {
        if (hombre.isSelected()) {
            return Sexo.MASCULINO;
        }
        return mujer.isSelected() ? Sexo.FEMENINO : null;
    }

    public String claseSeleccionada() {
        return (String) modeloClases.getSelectedItem();
    }

    public String afinidadSeleccionada() {
        return (String) modeloAfinidades.getSelectedItem();
    }

    /** Construye el personaje; el controlador debe haber validado antes nombre, sexo, clase y afinidad. */
    public Personaje leerFormulario() {
        return new Personaje(nombre(), sexo(), claseSeleccionada(), Utilidades.valor(nivel),
                estadisticas.primera(), estadisticas.segunda(), afinidadSeleccionada(), lord.isSelected(),
                armas.leer(), Utilidades.limpiar(descripcion.getText()));
    }

    public void limpiarFormulario() {
        nombre.setText("");
        descripcion.setText("");
        grupoSexo.clearSelection();
        lord.setSelected(false);
        nombre.requestFocusInWindow();
    }

    // ------------------------------------------------------------------ desplegables

    public void fijarClases(List<String> nombres) {
        Utilidades.rellenarCombo(modeloClases, nombres);
    }

    public void fijarAfinidades(List<String> nombres) {
        Utilidades.rellenarCombo(modeloAfinidades, nombres);
    }

    // ------------------------------------------------------------------ accesores

    public JButton botonAgregar() {
        return agregar;
    }

    public JButton botonModificar() {
        return modificar;
    }

    public JButton botonBorrar() {
        return borrar;
    }

    public JButton botonVerEstadisticas() {
        return verEstadisticas;
    }

    public ModeloTabla<Personaje> modelo() {
        return modelo;
    }

    public JTable tabla() {
        return tabla;
    }
}
