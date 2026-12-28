package com.tacticianwars.util;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import net.miginfocom.swing.MigLayout;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.table.TableModel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Utilidades transversales de la aplicación: hilos, fábrica de componentes Swing, diálogos,
 * validaciones, formateo y carga de recursos.
 * <p>
 * Reglas de diseño:
 * <ul>
 *   <li>Clase {@code final} no instanciable; todos los métodos son {@code static}.</li>
 *   <li>Sin estado mutable. Las únicas constantes son el ejecutor de hilos virtuales (referencia
 *       final, se apaga en {@link #apagarHilos()}) y un borde inmutable y sin estado.</li>
 *   <li>No depende del modelo de dominio: es reutilizable en cualquier proyecto Swing.</li>
 * </ul>
 */
public final class Utilidades {

    private Utilidades() {
        throw new AssertionError("Utilidades no se instancia");
    }

    // =====================================================================================
    //  HILOS
    // =====================================================================================

    /**
     * Ejecutor de hilos virtuales para todo el trabajo bloqueante (SQL, disco). Crear un hilo
     * virtual cuesta unos cientos de bytes, así que no hace falta un pool.
     */
    private static final ExecutorService HILOS = Executors.newVirtualThreadPerTaskExecutor();

    /** Tarea en segundo plano sin resultado que puede lanzar excepciones comprobadas. */
    @FunctionalInterface
    public interface Tarea {
        void ejecutar() throws Exception;
    }

    /**
     * Ejecuta {@code tarea} en un hilo virtual y entrega el resultado (o el error) en el EDT.
     * Así el hilo gráfico nunca se bloquea con E/S.
     */
    public static <T> void enSegundoPlano(Callable<? extends T> tarea,
                                          Consumer<? super T> alTerminar,
                                          Consumer<? super Throwable> alFallar) {
        HILOS.execute(() -> {
            try {
                final T resultado = tarea.call();
                SwingUtilities.invokeLater(() -> alTerminar.accept(resultado));
            } catch (Throwable t) {
                SwingUtilities.invokeLater(() -> alFallar.accept(causaRaiz(t)));
            }
        });
    }

    /** Variante sin valor de retorno de {@link #enSegundoPlano(Callable, Consumer, Consumer)}. */
    public static void enSegundoPlano(Tarea tarea, Runnable alTerminar, Consumer<? super Throwable> alFallar) {
        HILOS.execute(() -> {
            try {
                tarea.ejecutar();
                SwingUtilities.invokeLater(alTerminar);
            } catch (Throwable t) {
                SwingUtilities.invokeLater(() -> alFallar.accept(causaRaiz(t)));
            }
        });
    }

    /** Ejecuta en el EDT: inmediatamente si ya estamos en él, si no lo encola. */
    public static void enEdt(Runnable accion) {
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
        } else {
            SwingUtilities.invokeLater(accion);
        }
    }

    /** Detiene el ejecutor esperando a que terminen las escrituras pendientes. */
    public static void apagarHilos() {
        HILOS.shutdown();
        try {
            if (!HILOS.awaitTermination(5, TimeUnit.SECONDS)) {
                HILOS.shutdownNow();
            }
        } catch (InterruptedException e) {
            HILOS.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private static Throwable causaRaiz(Throwable t) {
        Throwable actual = t;
        while (actual.getCause() != null && actual.getCause() != actual) {
            actual = actual.getCause();
        }
        return actual;
    }

    // =====================================================================================
    //  VALIDACIÓN Y TEXTO
    // =====================================================================================

    /** {@code true} si el texto es nulo, vacío o solo contiene espacios. */
    public static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }

    /** {@code true} si alguno de los textos está vacío (sin varargs para no crear arrays). */
    public static boolean algunoVacio(String a, String b) {
        return estaVacio(a) || estaVacio(b);
    }

    /** Texto recortado y nunca nulo. */
    public static String limpiar(String texto) {
        return texto == null ? "" : texto.strip();
    }

    /**
     * Escribe {@code "actual/maximo"} en un {@link StringBuilder} reutilizable, sin concatenar
     * {@code String} con {@code +} ni hacer autoboxing de los enteros.
     */
    public static StringBuilder fraccion(StringBuilder destino, int actual, int maximo) {
        destino.setLength(0);
        return destino.append(actual).append('/').append(maximo);
    }

    /** Limita un valor al intervalo [min, max]. */
    public static int acotar(int valor, int min, int max) {
        return Math.max(min, Math.min(max, valor));
    }

    // =====================================================================================
    //  COMPONENTES SWING
    // =====================================================================================

    /** Variante visual de un botón. Los colores son sobrios y legibles en temas claros y oscuros. */
    public enum EstiloBoton {
        NEUTRO(null),
        PRIMARIO("#2F8F5B", "#37A168", "#287A4E"),
        PELIGRO("#C94F4F", "#D96060", "#AD4343"),
        AVISO("#C28A2C", "#D19A3A", "#A87726"),
        ACENTO("#3D6FD8", "#4C7DE6", "#345FBA");

        private final String estilo;

        EstiloBoton(String fondo, String hover, String pulsado) {
            this("background: " + fondo + "; hoverBackground: " + hover + "; pressedBackground: " + pulsado
                    + "; foreground: #FFFFFF; borderWidth: 0; focusedBorderColor: #FFFFFF80; font: bold");
        }

        EstiloBoton(String estilo) {
            this.estilo = estilo;
        }
    }

    public static JButton boton(String texto, EstiloBoton estilo) {
        // FlatLaf fija un ancho mínimo de 72 px: si el layout se estrecha, el texto se truncaría
        // con «...». El mínimo real de un botón es su tamaño preferido.
        final JButton boton = new JButton(texto) {
            @Override
            public Dimension getMinimumSize() {
                return isMinimumSizeSet() ? super.getMinimumSize() : getPreferredSize();
            }
        };
        if (estilo.estilo != null) {
            boton.putClientProperty(FlatClientProperties.STYLE, estilo.estilo);
        }
        boton.setFocusPainted(true);
        return boton;
    }

    public static JButton boton(String texto, EstiloBoton estilo, ActionListener accion) {
        final JButton boton = boton(texto, estilo);
        boton.addActionListener(accion);
        return boton;
    }

    /** Spinner numérico entero con el ancho justo para el valor máximo. */
    public static JSpinner spinner(int inicial, int min, int max, int paso) {
        final JSpinner spinner = new JSpinner(new SpinnerNumberModel(acotar(inicial, min, max), min, max, paso));
        final JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor def) {
            def.getTextField().setColumns(Math.max(2, digitos(max)));
            def.getTextField().setHorizontalAlignment(SwingConstants.RIGHT);
        }
        return spinner;
    }

    /** Valor de un spinner numérico como primitiva (sin cast de {@code Object} a {@code Integer}). */
    public static int valor(JSpinner spinner) {
        return ((SpinnerNumberModel) spinner.getModel()).getNumber().intValue();
    }

    /** Fija el valor de un spinner numérico respetando sus límites. */
    public static void fijar(JSpinner spinner, int valor) {
        final SpinnerNumberModel modelo = (SpinnerNumberModel) spinner.getModel();
        final int min = ((Number) modelo.getMinimum()).intValue();
        final int max = ((Number) modelo.getMaximum()).intValue();
        modelo.setValue(acotar(valor, min, max));
    }

    private static int digitos(int n) {
        int d = 1;
        for (int v = Math.abs(n); v >= 10; v /= 10) {
            d++;
        }
        return d;
    }

    /** Campo de texto con marcador de posición (placeholder) y botón de limpiar de FlatLaf. */
    public static JTextField campoTexto(int columnas, String placeholder) {
        final JTextField campo = new JTextField(columnas);
        campo.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        campo.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, Boolean.TRUE);
        return campo;
    }

    /** Área de texto multilínea con ajuste de palabra, para descripciones. */
    public static JTextArea areaTexto(int filas, int columnas) {
        final JTextArea area = new JTextArea(filas, columnas);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    public static JLabel etiqueta(String texto) {
        return new JLabel(texto);
    }

    /** Etiqueta de texto atenuado, para cabeceras de columna o notas. */
    public static JLabel etiquetaSecundaria(String texto) {
        final JLabel etiqueta = new JLabel(texto);
        etiqueta.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground; font: -1");
        return etiqueta;
    }

    /** Título de sección según la escala tipográfica de FlatLaf ({@code h1}…{@code h4}). */
    public static JLabel titulo(String texto, String nivel) {
        final JLabel etiqueta = new JLabel(texto);
        etiqueta.putClientProperty(FlatClientProperties.STYLE_CLASS, nivel);
        return etiqueta;
    }

    /**
     * Texto informativo multilínea, no editable y transparente. Sustituye a los {@code JTextPane}
     * deshabilitados del original, que se veían grises e ilegibles.
     */
    public static JTextArea nota(String texto) {
        final JTextArea area = new JTextArea(texto);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
        return area;
    }

    /**
     * Panel «tarjeta» con borde redondeado, relleno uniforme y un título opcional en la primera fila.
     *
     * @param restricciones restricciones de layout de MigLayout (p. ej. {@code "insets 0, fillx"})
     * @param columnas      restricciones de columnas de MigLayout
     */
    public static JPanel tarjeta(String titulo, String restricciones, String columnas) {
        final JPanel panel = new JPanel(new MigLayout(restricciones, columnas));
        panel.setBorder(BORDE_TARJETA);
        if (titulo != null) {
            panel.add(titulo(titulo, "h4"), "span, alignx left, wrap, gapbottom 4");
        }
        return panel;
    }

    /** Tabla de solo lectura, con selección de una fila, ordenable y con altura de fila cómoda. */
    public static JTable tabla(TableModel modelo) {
        final JTable tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.setFillsViewportHeight(true);
        tabla.setRowHeight(26);
        tabla.setShowHorizontalLines(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        return tabla;
    }

    /**
     * Fija el ancho preferido (y la mitad como mínimo) de una columna para que los textos largos
     * no aparezcan truncados con «...» al repartir el ancho de la tabla.
     */
    public static void anchoColumna(JTable tabla, int columna, int anchoPreferido) {
        if (columna < tabla.getColumnCount()) {
            tabla.getColumnModel().getColumn(columna).setPreferredWidth(anchoPreferido);
            tabla.getColumnModel().getColumn(columna).setMinWidth(anchoPreferido / 2);
        }
    }

    /** Agrupa componentes en una fila horizontal transparente (radios, botones contiguos…). */
    public static JPanel fila(Component... componentes) {
        final JPanel panel = new JPanel(new MigLayout("insets 0, gap 12"));
        panel.setOpaque(false);
        for (Component c : componentes) {
            panel.add(c);
        }
        return panel;
    }

    /** Índice en el modelo de la fila seleccionada (tiene en cuenta la ordenación) o {@code -1}. */
    public static int filaSeleccionada(JTable tabla) {
        final int vista = tabla.getSelectedRow();
        return vista < 0 ? -1 : tabla.convertRowIndexToModel(vista);
    }

    public static JScrollPane scroll(Component contenido) {
        final JScrollPane scroll = new JScrollPane(contenido);
        scroll.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        return scroll;
    }

    /**
     * Renderizador de listas/combos que muestra un texto (y opcionalmente un icono) calculado a
     * partir del elemento, p. ej. el nombre traducido de un enum. Evita sobrescribir {@code toString()}.
     */
    public static <E> ListCellRenderer<Object> renderizador(Class<E> tipo, Function<? super E, String> texto,
                                                            Function<? super E, Icon> icono) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (tipo.isInstance(valor)) {
                    final E elemento = tipo.cast(valor);
                    setText(texto.apply(elemento));
                    setIcon(icono == null ? null : icono.apply(elemento));
                }
                return this;
            }
        };
    }

    /**
     * Sustituye el contenido de un combo conservando la selección actual si sigue existiendo.
     * Una sola pasada, sin crear arrays intermedios.
     */
    public static void rellenarCombo(DefaultComboBoxModel<String> combo, List<String> valores) {
        final Object seleccionado = combo.getSelectedItem();
        combo.removeAllElements();
        combo.addAll(valores);
        if (seleccionado != null && valores.contains(seleccionado)) {
            combo.setSelectedItem(seleccionado);
        } else if (!valores.isEmpty()) {
            combo.setSelectedItem(valores.getFirst());
        }
    }

    /** Asocia un atajo de teclado global de la ventana a una acción. */
    public static void atajo(JComponent raiz, KeyStroke tecla, String nombre, Runnable accion) {
        raiz.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(tecla, nombre);
        raiz.getActionMap().put(nombre, new javax.swing.AbstractAction(nombre) {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }

    /**
     * Elimina recursivamente todos los {@link ActionListener} de botones y combos de un contenedor.
     * Se llama al cerrar ventanas y diálogos para que ningún controlador retenga la vista (y viceversa)
     * y el recolector pueda liberar el árbol completo de componentes.
     */
    public static void desvincularListeners(Container raiz) {
        for (Component hijo : raiz.getComponents()) {
            if (hijo instanceof AbstractButton boton) {
                for (ActionListener l : boton.getActionListeners()) {
                    boton.removeActionListener(l);
                }
            } else if (hijo instanceof JComboBox<?> combo) {
                for (ActionListener l : combo.getActionListeners()) {
                    combo.removeActionListener(l);
                }
            }
            if (hijo instanceof Container contenedor) {
                desvincularListeners(contenedor);
            }
        }
    }

    /** Instala un Look&amp;Feel FlatLaf y, si se pide, repinta todas las ventanas abiertas. */
    public static void instalarLookAndFeel(FlatLaf laf, boolean actualizarVentanas) {
        FlatLaf.setup(laf);
        if (actualizarVentanas) {
            FlatLaf.updateUI();
        }
    }

    /** Borde redondeado que lee el color del tema en cada repintado (sobrevive a un cambio de tema). */
    private static final Border BORDE_TARJETA = new BordeTarjeta();

    private static final class BordeTarjeta extends AbstractBorder {
        private static final int RADIO = 12;
        private static final Insets MARGEN = new Insets(12, 14, 12, 14);

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int ancho, int alto) {
            final Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                final Color color = UIManager.getColor("Component.borderColor");
                g2.setColor(color != null ? color : Color.GRAY);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(x, y, ancho - 1, alto - 1, RADIO, RADIO);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return getBorderInsets(c, new Insets(0, 0, 0, 0));
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(MARGEN.top, MARGEN.left, MARGEN.bottom, MARGEN.right);
            return insets;
        }
    }

    // =====================================================================================
    //  DIÁLOGOS
    // =====================================================================================

    public static void info(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component padre, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    /** Pregunta Sí/No; devuelve {@code true} solo si se pulsa «Sí». */
    public static boolean confirmar(Component padre, String titulo, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, titulo, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Pide un texto; devuelve {@code null} si se cancela. */
    public static String pedirTexto(Component padre, String titulo, String mensaje) {
        return JOptionPane.showInputDialog(padre, mensaje, titulo, JOptionPane.QUESTION_MESSAGE);
    }

    /** Muestra una lista desplegable de opciones; devuelve {@code null} si se cancela. */
    public static <E> E elegir(Component padre, String titulo, String mensaje, E[] opciones, E inicial) {
        final Object elegido = JOptionPane.showInputDialog(padre, mensaje, titulo,
                JOptionPane.QUESTION_MESSAGE, null, opciones, inicial);
        if (elegido == null) {
            return null;
        }
        for (E opcion : opciones) {
            if (opcion == elegido) {
                return opcion;
            }
        }
        return null;
    }

    // =====================================================================================
    //  RECURSOS (imágenes y fuentes)
    // =====================================================================================

    /** Carga una imagen del classpath. Lanza {@link UncheckedIOException} si no existe. */
    public static BufferedImage imagenRecurso(String ruta) {
        try (InputStream in = Utilidades.class.getResourceAsStream(ruta)) {
            if (in == null) {
                throw new IOException("Recurso no encontrado: " + ruta);
            }
            return ImageIO.read(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Carga una imagen del disco; devuelve {@code null} si no existe o no es legible. */
    public static BufferedImage imagenFichero(Path ruta) {
        if (!Files.isRegularFile(ruta)) {
            return null;
        }
        try (InputStream in = Files.newInputStream(ruta)) {
            return ImageIO.read(in);
        } catch (IOException e) {
            return null;
        }
    }

    public static ImageIcon icono(String ruta) {
        return new ImageIcon(imagenRecurso(ruta));
    }

    /** Escala una imagen con interpolación suave para mostrarla nítida. */
    public static ImageIcon iconoEscalado(Image imagen, int ancho, int alto) {
        return new ImageIcon(imagen.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
    }

    /** Carga una fuente TrueType del classpath; devuelve {@code respaldo} si falla. */
    public static Font fuenteRecurso(String ruta, Font respaldo) {
        try (InputStream in = Utilidades.class.getResourceAsStream(ruta)) {
            if (in == null) {
                return respaldo;
            }
            return Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (IOException | FontFormatException e) {
            return respaldo;
        }
    }
}
