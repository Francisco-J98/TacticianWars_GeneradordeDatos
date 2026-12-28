package com.tacticianwars.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.tacticianwars.config.Tema;
import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.util.Utilidades.EstiloBoton;
import net.miginfocom.swing.MigLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.KeyEvent;

/**
 * Ventana principal: pestañas + panel lateral + barra de estado.
 * <p>
 * Construida 100&nbsp;% por código con MigLayout (sin {@code setBounds}, sin {@code null} layout):
 * se adapta al tamaño de la ventana y a cualquier escala de pantalla. Ya no expone componentes
 * {@code static}: en el original todos los JTable/JSpinner eran estáticos y retenían la ventana
 * entera en memoria aunque se cerrase.
 */
public final class VentanaPrincipal extends JFrame {

    public static final String VERSION = "v2.0.0";
    private static final String COPYRIGHT = "Copyright © Tactician's Wars 202X";
    private static final int MS_MENSAJE_ESTADO = 6_000;

    private final PanelClases panelClases;
    private final PanelPersonajes panelPersonajes;
    private final PanelUtiles panelUtiles;
    private final PanelAfinidades panelAfinidades;

    private final JComboBox<Tema> selectorTema = new JComboBox<>(Tema.VALORES);
    private final JButton botonIdioma;
    private final JButton botonAyuda;
    private final JMenuItem menuAyuda;

    private final JLabel estado = new JLabel(" ");
    /** Un único temporizador reutilizado para borrar la barra de estado (no se crea uno por mensaje). */
    private final Timer temporizadorEstado;

    public VentanaPrincipal(Textos t, Tema temaActual) {
        super(t.get(Texto.TITULO_APP));
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setIconImages(Recursos.iconosVentana());
        setMinimumSize(new Dimension(1180, 760));

        panelClases = new PanelClases(t);
        panelPersonajes = new PanelPersonajes(t);
        panelUtiles = new PanelUtiles(t);
        panelAfinidades = new PanelAfinidades(t);

        final JTabbedPane pestanas = new JTabbedPane();
        pestanas.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE, FlatClientProperties.TABBED_PANE_TAB_TYPE_CARD);
        pestanas.addTab(t.get(Texto.TAB_CLASES), panelClases);
        pestanas.addTab(t.get(Texto.TAB_PERSONAJES), panelPersonajes);
        pestanas.addTab(t.get(Texto.TAB_UTILES), panelUtiles);
        pestanas.addTab(t.get(Texto.TAB_AFINIDADES), panelAfinidades);

        // --- Panel lateral
        selectorTema.setRenderer(Utilidades.renderizador(Tema.class, tema -> t.get(tema.texto()), null));
        selectorTema.setSelectedItem(temaActual);
        botonIdioma = Utilidades.boton(t.get(Texto.CAMBIAR_IDIOMA), EstiloBoton.ACENTO);
        botonAyuda = Utilidades.boton(t.get(Texto.AYUDA), EstiloBoton.NEUTRO);

        final JLabel titulo = new JLabel(t.get(Texto.TITULO_APP), SwingConstants.CENTER);
        titulo.setFont(Recursos.fuenteTitulo());

        final JPanel lateral = new JPanel(new MigLayout("fillx, insets 16 8 16 16, gap 8", "[grow, fill]", ""));
        lateral.add(titulo, "wrap, gapbottom 8");
        lateral.add(Utilidades.etiquetaSecundaria(t.get(Texto.TEMA)), "wrap");
        lateral.add(selectorTema, "wrap");
        lateral.add(botonIdioma, "wrap, gaptop 8");
        lateral.add(botonAyuda, "wrap");
        lateral.add(new JLabel(Recursos.logo(), SwingConstants.CENTER), "wrap, pushy, aligny bottom");
        lateral.add(Utilidades.etiquetaSecundaria(VERSION), "center, wrap");
        lateral.add(Utilidades.etiquetaSecundaria(COPYRIGHT), "center");

        // --- Menú (F1 abre la ayuda, como en la versión con JavaHelp)
        menuAyuda = new JMenuItem(t.get(Texto.AYUDA));
        menuAyuda.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        final JMenu menu = new JMenu(t.get(Texto.AYUDA));
        menu.add(menuAyuda);
        final JMenuBar barraMenu = new JMenuBar();
        barraMenu.add(menu);
        setJMenuBar(barraMenu);

        // --- Barra de estado
        estado.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 16, 6, 16));
        temporizadorEstado = new Timer(MS_MENSAJE_ESTADO, e -> estado.setText(" "));
        temporizadorEstado.setRepeats(false);

        final JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(pestanas, BorderLayout.CENTER);
        raiz.add(lateral, BorderLayout.EAST);
        raiz.add(estado, BorderLayout.SOUTH);
        setContentPane(raiz);

        setSize(1360, 820);
        setLocationRelativeTo(null);
    }

    /**
     * Muestra un mensaje en la barra de estado (sustituye a los JOptionPane de «Registro agregado
     * satisfactoriamente», que obligaban a pulsar Aceptar tras cada operación).
     */
    public void mostrarEstado(String mensaje, boolean esError) {
        estado.putClientProperty(FlatClientProperties.STYLE,
                esError ? "foreground: $Actions.Red" : "foreground: $Label.foreground");
        estado.setText(mensaje);
        temporizadorEstado.restart();
    }

    /** Libera listeners, temporizador y recursos nativos de la ventana. */
    public void liberar() {
        temporizadorEstado.stop();
        for (var l : temporizadorEstado.getActionListeners()) {
            temporizadorEstado.removeActionListener(l);
        }
        for (var l : getWindowListeners()) {
            removeWindowListener(l);
        }
        Utilidades.desvincularListeners(getContentPane());
        for (var l : menuAyuda.getActionListeners()) {
            menuAyuda.removeActionListener(l);
        }
        dispose();
    }

    public PanelClases clases() {
        return panelClases;
    }

    public PanelPersonajes personajes() {
        return panelPersonajes;
    }

    public PanelUtiles utiles() {
        return panelUtiles;
    }

    public PanelAfinidades afinidades() {
        return panelAfinidades;
    }

    public JComboBox<Tema> selectorTema() {
        return selectorTema;
    }

    public JButton botonIdioma() {
        return botonIdioma;
    }

    public JButton botonAyuda() {
        return botonAyuda;
    }

    public JMenuItem menuAyuda() {
        return menuAyuda;
    }
}
