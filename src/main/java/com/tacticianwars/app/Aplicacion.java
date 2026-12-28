package com.tacticianwars.app;

import com.tacticianwars.config.GestorPreferencias;
import com.tacticianwars.config.Preferencias;
import com.tacticianwars.controlador.ControladorPrincipal;
import com.tacticianwars.datos.Repositorios;
import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.vista.Recursos;

import javax.swing.UIManager;

/**
 * Ciclo de vida de la aplicación: Look&amp;Feel, verificación, apertura de la BD, creación de la
 * ventana, cambio de idioma en caliente y cierre ordenado de todos los recursos.
 */
public final class Aplicacion implements ControladorPrincipal.Ciclo {

    private static final System.Logger LOG = System.getLogger(Aplicacion.class.getName());

    private final GestorPreferencias gestorPreferencias;
    private final String urlBaseDatos;
    private Preferencias preferencias;
    private Repositorios repos;
    private ControladorPrincipal controlador;

    public Aplicacion(GestorPreferencias gestorPreferencias, Preferencias preferencias, String urlBaseDatos) {
        this.gestorPreferencias = gestorPreferencias;
        this.preferencias = preferencias;
        this.urlBaseDatos = urlBaseDatos;
    }

    /** Debe llamarse en el EDT. */
    public void arrancar(boolean pedirVerificacion) {
        instalarAspecto();
        final Textos textos = new Textos(preferencias.idioma());
        if (pedirVerificacion && !VerificadorAcceso.verificar(textos)) {
            Utilidades.apagarHilos();
            return;
        }
        // La BD y las imágenes se abren en un hilo virtual; el EDT queda libre.
        Utilidades.enSegundoPlano(() -> {
            Recursos.precargar();
            return Repositorios.abrir(urlBaseDatos);
        }, abiertos -> {
            repos = abiertos;
            crearVentana(textos);
        }, error -> {
            LOG.log(System.Logger.Level.ERROR, "No se pudo abrir la base de datos", error);
            Utilidades.error(null, textos.get(Texto.TITULO_APP), textos.get(Texto.ERROR_CONECTAR) + "\n" + error.getMessage());
            Utilidades.apagarHilos();
        });
    }

    private void instalarAspecto() {
        // Ajustes globales de FlatLaf: esquinas redondeadas y barras de desplazamiento discretas.
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.showButtons", Boolean.FALSE);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("TabbedPane.showTabSeparators", Boolean.TRUE);
        UIManager.put("Table.showVerticalLines", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        Utilidades.instalarLookAndFeel(preferencias.tema().crearLookAndFeel(), false);
    }

    private void crearVentana(Textos textos) {
        controlador = new ControladorPrincipal(textos, preferencias, repos, this);
        controlador.mostrar();
    }

    @Override
    public void cambiarPreferencias(Preferencias nuevas, boolean reconstruirVentana) {
        preferencias = nuevas;
        Utilidades.enSegundoPlano(() -> gestorPreferencias.guardar(nuevas), () -> { },
                error -> LOG.log(System.Logger.Level.WARNING, "No se pudo guardar parametros.conf", error));
        if (reconstruirVentana) {
            // Se libera la ventana anterior (listeners, temporizadores, recursos nativos) antes de
            // crear la nueva; la conexión a la BD se reutiliza.
            controlador.liberar();
            controlador = null;
            crearVentana(new Textos(nuevas.idioma()));
        }
    }

    @Override
    public void salir() {
        if (controlador != null) {
            controlador.liberar();
            controlador = null;
        }
        // Primero se espera a que terminen las escrituras pendientes y luego se cierra la conexión.
        Utilidades.apagarHilos();
        if (repos != null) {
            try {
                repos.close();
            } catch (RuntimeException e) {
                LOG.log(System.Logger.Level.WARNING, "Error al cerrar la base de datos", e);
            }
            repos = null;
        }
    }
}
