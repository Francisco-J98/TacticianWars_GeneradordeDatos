package com.tacticianwars.vista;

import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.util.Utilidades;

import javax.swing.DefaultListModel;
import javax.swing.JEditorPane;
import javax.swing.JList;
import javax.swing.JSplitPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.HyperlinkEvent;
import java.awt.Dimension;
import java.awt.Window;
import java.io.IOException;
import java.net.URL;

/**
 * Visor de ayuda ligero: índice a la izquierda y páginas HTML a la derecha.
 * <p>
 * Sustituye a JavaHelp 2.0 (librería abandonada en 2005, sin artefacto Maven mantenido y con
 * problemas en JDK modernos). Reutiliza las mismas páginas HTML del proyecto original, que ahora
 * viven en {@code src/main/resources/ayuda}.
 */
public final class DialogoAyuda extends DialogoBase {

    /** Entradas del índice (equivalente a los antiguos toc.xml + map_file.jhm). */
    private record Seccion(String titulo, String fichero) {
        @Override
        public String toString() {
            return titulo;
        }
    }

    private final JEditorPane visor = new JEditorPane();

    private DialogoAyuda(Window padre, Textos t) {
        super(padre, t.get(Texto.AYUDA), ModalityType.MODELESS);

        final DefaultListModel<Seccion> secciones = new DefaultListModel<>();
        secciones.addElement(new Seccion(t.get(Texto.TITULO_APP), "main.html"));
        secciones.addElement(new Seccion(t.get(Texto.TAB_CLASES), "Clases.html"));
        secciones.addElement(new Seccion(t.get(Texto.TAB_PERSONAJES), "Personajes.html"));
        secciones.addElement(new Seccion(t.get(Texto.TAB_UTILES), "Utiles.html"));
        secciones.addElement(new Seccion(t.get(Texto.TAB_AFINIDADES), "Afinidades.html"));
        secciones.addElement(new Seccion(VentanaPrincipal.VERSION, "VerAct.html"));

        final JList<Seccion> indice = new JList<>(secciones);
        indice.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        indice.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && indice.getSelectedValue() != null) {
                cargar(indice.getSelectedValue().fichero());
            }
        });

        visor.setEditable(false);
        visor.setContentType("text/html");
        visor.addHyperlinkListener(e -> {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED && e.getURL() != null) {
                cargar(e.getURL());
            }
        });

        final JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                Utilidades.scroll(indice), Utilidades.scroll(visor));
        division.setDividerLocation(220);
        division.setPreferredSize(new Dimension(1000, 640));
        indice.setSelectedIndex(0);
        mostrar(division);
    }

    private void cargar(String fichero) {
        final URL url = DialogoAyuda.class.getResource(Recursos.RUTA_AYUDA + fichero);
        if (url != null) {
            cargar(url);
        }
    }

    private void cargar(URL url) {
        try {
            visor.setPage(url);
        } catch (IOException e) {
            visor.setText("<html><body><p>" + url + "</p></body></html>");
        }
    }

    public static void abrir(Window padre, Textos textos) {
        new DialogoAyuda(padre, textos);
    }
}
