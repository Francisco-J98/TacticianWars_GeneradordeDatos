package com.tacticianwars.vista;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Arma;
import com.tacticianwars.modelo.Objeto;
import com.tacticianwars.modelo.RangoArma;
import com.tacticianwars.modelo.TipoArma;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.util.Utilidades.EstiloBoton;
import net.miginfocom.swing.MigLayout;

import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.util.List;

/**
 * Pestaña «Objetos y Armas». El tipo de útil se elige con dos radios (antes un botón que abría un
 * diálogo) y los campos de arma se habilitan solo cuando procede.
 */
public final class PanelUtiles extends JPanel {

    private final JRadioButton esObjeto;
    private final JRadioButton esArma;
    private final JTextField nombre;
    private final JSpinner usos = Utilidades.spinner(1, 1, Objeto.USOS_MAX, 1);
    private final JSpinner precioUso = Utilidades.spinner(0, 0, Objeto.PRECIO_USO_MAX, 10);
    private final JComboBox<TipoArma> tipoArma = new JComboBox<>(TipoArma.VALORES);
    private final JComboBox<RangoArma> rango = new JComboBox<>(RangoArma.VALORES);
    private final JSpinner golpe = Utilidades.spinner(50, 50, 100, 5);
    private final JSpinner danio = Utilidades.spinner(0, 0, 30, 1);
    private final JSpinner critico = Utilidades.spinner(0, 0, 100, 5);
    private final JSpinner alcance = Utilidades.spinner(1, 1, 4, 1);
    /** Componentes que solo tienen sentido para armas (pre-asignado, se recorre sin crear iteradores). */
    private final JComponent[] camposArma = {tipoArma, rango, golpe, danio, critico, alcance};

    private final JButton agregar;
    private final JButton borrarObjeto;
    private final JButton borrarArma;

    private final ModeloTabla<Objeto> modeloObjetos;
    private final ModeloTabla<Arma> modeloArmas;
    private final JTable tablaObjetos;
    private final JTable tablaArmas;

    public PanelUtiles(Textos t) {
        super(new MigLayout("fill, insets 16, gap 12", "[][grow, fill]", "[grow, fill][grow, fill]"));

        esObjeto = new JRadioButton(t.get(Texto.OBJETO), true);
        esArma = new JRadioButton(t.get(Texto.ARMA));
        final ButtonGroup grupo = new ButtonGroup();
        grupo.add(esObjeto);
        grupo.add(esArma);
        esObjeto.addItemListener(e -> actualizarCamposArma());

        nombre = Utilidades.campoTexto(16, t.get(Texto.NOMBRE));
        tipoArma.setRenderer(Utilidades.renderizador(TipoArma.class, a -> t.get(a.nombre()), Recursos::arma));

        // --- Formulario
        final JPanel form = Utilidades.tarjeta(t.get(Texto.TAB_UTILES), "insets 0, gap 8", "[right][grow, fill]");
        form.add(Utilidades.etiqueta(t.get(Texto.TIPO)));
        form.add(Utilidades.fila(esObjeto, esArma), "wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.NOMBRE)));
        form.add(nombre, "wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.USOS)));
        form.add(usos, "w 80!, growx 0, wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.PRECIO_USO)));
        form.add(precioUso, "w 100!, growx 0, wrap");

        form.add(Utilidades.titulo(t.get(Texto.ARMA), "h4"), "span, alignx left, gaptop 12, wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.TIPO_ARMA)));
        form.add(tipoArma, "wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.RANGO)));
        form.add(rango, "w 80!, growx 0, wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.GOLPE)));
        form.add(golpe, "w 80!, growx 0, wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.PODER)));
        form.add(danio, "w 80!, growx 0, wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.CRITICO)));
        form.add(critico, "w 80!, growx 0, wrap");
        form.add(Utilidades.etiqueta(t.get(Texto.ALCANCE)));
        form.add(alcance, "w 80!, growx 0, wrap");

        agregar = Utilidades.boton(t.get(Texto.AGREGAR), EstiloBoton.PRIMARIO);
        form.add(agregar, "span, growx, gaptop 12, wrap");
        form.add(new JLabel(Recursos.abel()), "gaptop push, aligny bottom");
        form.add(Utilidades.nota(t.get(Texto.MENSAJE_UTILES)), "w 120:200:, aligny bottom");
        add(form, "spany 2, growy");

        // --- Tablas
        modeloObjetos = new ModeloTabla<>(List.of(
                ModeloTabla.Columna.texto(t.get(Texto.NOMBRE), Objeto::nombre),
                ModeloTabla.Columna.entero(t.get(Texto.USOS), Objeto::usos),
                ModeloTabla.Columna.entero(t.get(Texto.PRECIO_USO), Objeto::precioUso),
                ModeloTabla.Columna.entero(t.get(Texto.PRECIO), Objeto::precio)));
        modeloArmas = new ModeloTabla<>(List.of(
                ModeloTabla.Columna.texto(t.get(Texto.NOMBRE), Arma::nombre),
                ModeloTabla.Columna.entero(t.get(Texto.USOS), Arma::usos),
                ModeloTabla.Columna.entero(t.get(Texto.PRECIO_USO), Arma::precioUso),
                ModeloTabla.Columna.entero(t.get(Texto.PRECIO), Arma::precio),
                ModeloTabla.Columna.texto(t.get(Texto.TIPO_ARMA), a -> t.get(a.tipo().nombre())),
                ModeloTabla.Columna.texto(t.get(Texto.RANGO), a -> a.rango().name()),
                ModeloTabla.Columna.entero(t.get(Texto.GOLPE), Arma::golpe),
                ModeloTabla.Columna.entero(t.get(Texto.PODER), Arma::danio),
                ModeloTabla.Columna.entero(t.get(Texto.CRITICO), Arma::critico),
                ModeloTabla.Columna.entero(t.get(Texto.ALCANCE), Arma::alcance)));
        tablaObjetos = Utilidades.tabla(modeloObjetos);
        tablaArmas = Utilidades.tabla(modeloArmas);
        Utilidades.anchoColumna(tablaObjetos, 0, 200);
        Utilidades.anchoColumna(tablaArmas, 0, 180);
        Utilidades.anchoColumna(tablaArmas, 2, 110);
        Utilidades.anchoColumna(tablaArmas, 4, 110);
        Utilidades.anchoColumna(tablaArmas, 5, 90);

        borrarObjeto = Utilidades.boton(t.get(Texto.ELIMINAR), EstiloBoton.PELIGRO);
        borrarArma = Utilidades.boton(t.get(Texto.ELIMINAR), EstiloBoton.PELIGRO);
        add(seccionTabla(t.get(Texto.OBJETO), tablaObjetos, borrarObjeto), "wrap");
        add(seccionTabla(t.get(Texto.ARMA), tablaArmas, borrarArma), "");

        actualizarCamposArma();
    }

    private static JPanel seccionTabla(String titulo, JTable tabla, JButton borrar) {
        final JPanel panel = new JPanel(new MigLayout("insets 0, fill", "[grow, fill][]", "[][grow, fill]"));
        panel.add(Utilidades.titulo(titulo, "h4"));
        panel.add(borrar, "wmin pref, wrap");
        panel.add(Utilidades.scroll(tabla), "span, grow");
        return panel;
    }

    private void actualizarCamposArma() {
        final boolean arma = esArma.isSelected();
        for (JComponent campo : camposArma) {
            campo.setEnabled(arma);
        }
    }

    // ------------------------------------------------------------------ lectura del formulario

    public boolean esArma() {
        return esArma.isSelected();
    }

    public String nombre() {
        return Utilidades.limpiar(nombre.getText());
    }

    public Objeto leerObjeto() {
        return new Objeto(nombre(), Utilidades.valor(usos), Utilidades.valor(precioUso));
    }

    public Arma leerArma() {
        return new Arma(nombre(), Utilidades.valor(usos), Utilidades.valor(precioUso),
                (TipoArma) tipoArma.getSelectedItem(), (RangoArma) rango.getSelectedItem(),
                Utilidades.valor(golpe), Utilidades.valor(danio), Utilidades.valor(critico),
                Utilidades.valor(alcance));
    }

    public void limpiarFormulario() {
        nombre.setText("");
        nombre.requestFocusInWindow();
    }

    // ------------------------------------------------------------------ accesores

    public JButton botonAgregar() {
        return agregar;
    }

    public JButton botonBorrarObjeto() {
        return borrarObjeto;
    }

    public JButton botonBorrarArma() {
        return borrarArma;
    }

    public ModeloTabla<Objeto> modeloObjetos() {
        return modeloObjetos;
    }

    public ModeloTabla<Arma> modeloArmas() {
        return modeloArmas;
    }

    public JTable tablaObjetos() {
        return tablaObjetos;
    }

    public JTable tablaArmas() {
        return tablaArmas;
    }
}
