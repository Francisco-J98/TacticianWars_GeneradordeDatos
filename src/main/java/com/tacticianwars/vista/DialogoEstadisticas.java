package com.tacticianwars.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Estadistica;
import com.tacticianwars.modelo.Personaje;
import com.tacticianwars.modelo.Sexo;
import com.tacticianwars.modelo.Stats;
import com.tacticianwars.util.Utilidades;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.util.Locale;

/**
 * Ficha visual de un personaje: barra por estadística (base / máximo de su clase) e imagen de la
 * clase. No modal: se pueden comparar varios personajes a la vez, y cada ficha se libera al cerrarla.
 */
public final class DialogoEstadisticas extends DialogoBase {

    private static final Color COLOR_HOMBRE = new Color(0x5B, 0x8D, 0xEF);
    private static final Color COLOR_MUJER = new Color(0xE0, 0x6C, 0x75);
    private static final int TAM_IMAGEN = 96;

    private DialogoEstadisticas(Window padre, Textos t, Personaje personaje, Stats maximos, BufferedImage imagenClase) {
        super(padre, personaje.nombre(), ModalityType.MODELESS);

        final JLabel nombre = new JLabel(personaje.nombre().toUpperCase(Locale.ROOT), SwingConstants.CENTER);
        nombre.setFont(Recursos.fuenteTitulo());
        nombre.setForeground(personaje.sexo() == Sexo.MASCULINO ? COLOR_HOMBRE : COLOR_MUJER);

        final JPanel raiz = new JPanel(new MigLayout("insets 20, gap 10 12",
                "[right]10[180!, fill]32[right]10[180!, fill]"));
        raiz.add(nombre, "span, growx, wrap");
        raiz.add(Utilidades.etiquetaSecundaria(personaje.clase()), "span, center, wrap, gapbottom 8");

        // Un único StringBuilder reutilizado para las 8 etiquetas «actual/máximo».
        final StringBuilder sb = new StringBuilder(8);
        final int mitad = Estadistica.TOTAL / 2;
        for (int fila = 0; fila < mitad; fila++) {
            agregarBarra(raiz, t, Estadistica.VALORES[fila], personaje.base(), maximos, sb, false);
            agregarBarra(raiz, t, Estadistica.VALORES[fila + mitad], personaje.base(), maximos, sb, true);
        }

        if (imagenClase != null) {
            raiz.add(new JLabel(Utilidades.iconoEscalado(imagenClase, TAM_IMAGEN, TAM_IMAGEN)),
                    "span, center, gaptop 12");
        }
        mostrar(raiz);
    }

    private static void agregarBarra(JPanel panel, Textos t, Estadistica e, Stats base, Stats maximos,
                                     StringBuilder sb, boolean finDeFila) {
        final int valor = base.get(e);
        final int maximo = Math.max(1, maximos.get(e));
        final JLabel etiqueta = new JLabel(t.get(e.texto()));
        etiqueta.setFont(Recursos.fuenteEstadistica());

        final JProgressBar barra = new JProgressBar(0, maximo);
        barra.setValue(Math.min(valor, maximo));
        barra.setStringPainted(true);
        barra.setString(Utilidades.fraccion(sb, valor, maximos.get(e)).toString());
        barra.setForeground(e.color());
        barra.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        barra.setPreferredSize(new java.awt.Dimension(180, 22));

        panel.add(etiqueta);
        panel.add(barra, finDeFila ? "wrap" : "");
    }

    /**
     * Abre la ficha. {@code imagenClase} se carga antes en un hilo virtual (desde
     * {@code ~/ClasesGenericas/<Clase>.png}) y puede ser {@code null}.
     */
    public static void abrir(Window padre, Textos textos, Personaje personaje, Stats maximosClase,
                             BufferedImage imagenClase) {
        new DialogoEstadisticas(padre, textos, personaje, maximosClase, imagenClase);
    }
}
