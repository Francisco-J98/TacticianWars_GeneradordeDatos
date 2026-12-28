package com.tacticianwars.vista;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Promocion;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.util.Utilidades.EstiloBoton;
import net.miginfocom.swing.MigLayout;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.util.List;
import java.util.Objects;

/**
 * Pestaña «Afinidades y Promociones». Las clases de la promoción se eligen en combos editables con
 * las clases existentes (antes eran campos de texto libres sin ninguna ayuda).
 */
public final class PanelAfinidades extends JPanel {

    private final JTextField nombreAfinidad;
    private final DefaultComboBoxModel<String> modeloBase = new DefaultComboBoxModel<>();
    private final DefaultComboBoxModel<String> modeloPromocionada = new DefaultComboBoxModel<>();
    private final JComboBox<String> claseBase = new JComboBox<>(modeloBase);
    private final JComboBox<String> clasePromocionada = new JComboBox<>(modeloPromocionada);

    private final JButton agregarAfinidad;
    private final JButton borrarAfinidad;
    private final JButton agregarPromocion;
    private final JButton borrarPromocion;

    private final ModeloTabla<String> modeloAfinidades;
    private final ModeloTabla<Promocion> modeloPromociones;
    private final JTable tablaAfinidades;
    private final JTable tablaPromociones;

    public PanelAfinidades(Textos t) {
        super(new MigLayout("fill, insets 16, gap 16", "[300!, fill][grow, fill]", "[grow, fill]"));

        nombreAfinidad = Utilidades.campoTexto(14, t.get(Texto.AFINIDAD));
        claseBase.setEditable(true);
        clasePromocionada.setEditable(true);

        agregarAfinidad = Utilidades.boton(t.get(Texto.AGREGAR), EstiloBoton.PRIMARIO);
        borrarAfinidad = Utilidades.boton(t.get(Texto.ELIMINAR), EstiloBoton.PELIGRO);
        agregarPromocion = Utilidades.boton(t.get(Texto.AGREGAR), EstiloBoton.PRIMARIO);
        borrarPromocion = Utilidades.boton(t.get(Texto.ELIMINAR), EstiloBoton.PELIGRO);

        modeloAfinidades = new ModeloTabla<>(List.of(
                ModeloTabla.Columna.texto(t.get(Texto.NOMBRE), s -> s)));
        modeloPromociones = new ModeloTabla<>(List.of(
                ModeloTabla.Columna.texto(t.get(Texto.BASE), Promocion::basica),
                ModeloTabla.Columna.texto(t.get(Texto.PROMOCIONA_A), Promocion::promocionada)));
        tablaAfinidades = Utilidades.tabla(modeloAfinidades);
        tablaPromociones = Utilidades.tabla(modeloPromociones);

        // --- Afinidades
        final JPanel afinidades = Utilidades.tarjeta(t.get(Texto.AFINIDAD), "insets 0, gap 8, fill",
                "[grow, fill][grow, fill]");
        afinidades.add(nombreAfinidad, "span, wrap");
        afinidades.add(agregarAfinidad);
        afinidades.add(borrarAfinidad, "wrap");
        afinidades.add(Utilidades.scroll(tablaAfinidades), "span, grow, pushy");
        add(afinidades);

        // --- Promociones
        final JPanel promociones = Utilidades.tarjeta(t.get(Texto.PROMOCIONES), "insets 0, gap 8, fill",
                "[grow, fill][grow, fill][][]");
        promociones.add(Utilidades.etiquetaSecundaria(t.get(Texto.BASE)));
        promociones.add(Utilidades.etiquetaSecundaria(t.get(Texto.PROMOCIONADA)), "wrap");
        promociones.add(claseBase, "wmin 120");
        promociones.add(clasePromocionada, "wmin 120");
        promociones.add(agregarPromocion, "wmin pref");
        promociones.add(borrarPromocion, "wmin pref, wrap");
        promociones.add(Utilidades.scroll(tablaPromociones), "span, grow, pushy");
        add(promociones);
    }

    // ------------------------------------------------------------------ lectura del formulario

    public String nombreAfinidad() {
        return Utilidades.limpiar(nombreAfinidad.getText());
    }

    public void limpiarAfinidad() {
        nombreAfinidad.setText("");
        nombreAfinidad.requestFocusInWindow();
    }

    public String claseBase() {
        return Utilidades.limpiar(Objects.toString(claseBase.getEditor().getItem(), ""));
    }

    public String clasePromocionada() {
        return Utilidades.limpiar(Objects.toString(clasePromocionada.getEditor().getItem(), ""));
    }

    public void fijarClases(List<String> nombres) {
        Utilidades.rellenarCombo(modeloBase, nombres);
        Utilidades.rellenarCombo(modeloPromocionada, nombres);
    }

    // ------------------------------------------------------------------ accesores

    public JButton botonAgregarAfinidad() {
        return agregarAfinidad;
    }

    public JButton botonBorrarAfinidad() {
        return borrarAfinidad;
    }

    public JButton botonAgregarPromocion() {
        return agregarPromocion;
    }

    public JButton botonBorrarPromocion() {
        return borrarPromocion;
    }

    public ModeloTabla<String> modeloAfinidades() {
        return modeloAfinidades;
    }

    public ModeloTabla<Promocion> modeloPromociones() {
        return modeloPromociones;
    }

    public JTable tablaAfinidades() {
        return tablaAfinidades;
    }

    public JTable tablaPromociones() {
        return tablaPromociones;
    }
}
