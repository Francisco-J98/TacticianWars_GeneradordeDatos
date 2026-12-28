package com.tacticianwars.vista;

import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.NivelesArma;
import com.tacticianwars.modelo.TipoArma;
import com.tacticianwars.util.Utilidades;
import net.miginfocom.swing.MigLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;

/**
 * Rejilla reutilizable de los 8 niveles de arma (icono + spinner 0-251). Sustituye a los tres
 * bloques idénticos de 16 componentes del original (pestaña Clases, Personajes y VenModClase).
 */
public final class EditorArmas extends JPanel {

    private final JSpinner[] spinners = new JSpinner[TipoArma.TOTAL];

    public EditorArmas(Textos textos) {
        super(new MigLayout("insets 0, gapy 6", "[]6[70!]20[]6[70!]"));
        setOpaque(false);
        for (TipoArma tipo : TipoArma.VALORES) {
            final JLabel icono = new JLabel(Recursos.arma(tipo));
            icono.setToolTipText(textos.get(tipo.nombre()));
            final JSpinner spinner = Utilidades.spinner(0, 0, NivelesArma.MAXIMO, 1);
            spinner.setToolTipText(textos.get(tipo.nombre()));
            spinners[tipo.ordinal()] = spinner;
            add(icono);
            add(spinner, tipo.ordinal() % 2 == 1 ? "growx, wrap" : "growx");
        }
    }

    public NivelesArma leer() {
        return NivelesArma.desde(t -> Utilidades.valor(spinners[t.ordinal()]));
    }

    public void cargar(NivelesArma niveles) {
        for (TipoArma tipo : TipoArma.VALORES) {
            Utilidades.fijar(spinners[tipo.ordinal()], niveles.get(tipo));
        }
    }
}
