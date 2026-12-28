package com.tacticianwars.controlador;

import com.tacticianwars.config.Preferencias;
import com.tacticianwars.config.Tema;
import com.tacticianwars.datos.Repositorios;
import com.tacticianwars.i18n.Idioma;
import com.tacticianwars.i18n.Texto;
import com.tacticianwars.i18n.Textos;
import com.tacticianwars.modelo.Arma;
import com.tacticianwars.modelo.Clase;
import com.tacticianwars.modelo.Objeto;
import com.tacticianwars.modelo.Personaje;
import com.tacticianwars.modelo.Promocion;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.vista.DialogoAyuda;
import com.tacticianwars.vista.ModeloTabla;
import com.tacticianwars.vista.VentanaPrincipal;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Controlador de la ventana principal: carga inicial, tema, idioma, ayuda y coordinación entre
 * pestañas. Cada pestaña tiene su propio controlador (antes había un único {@code Controlador} de
 * 840 líneas con una cadena de {@code if (o == V.boton…)}).
 */
public final class ControladorPrincipal {

    private static final System.Logger LOG = System.getLogger(ControladorPrincipal.class.getName());

    /** Acciones que dependen del ciclo de vida de la aplicación (las implementa {@code Aplicacion}). */
    public interface Ciclo {
        void cambiarPreferencias(Preferencias nuevas, boolean reconstruirVentana);

        void salir();
    }

    /** Resultado de la carga inicial, obtenido en un hilo virtual. */
    private record DatosIniciales(List<Clase> clases, List<Personaje> personajes, List<Objeto> objetos,
                                  List<Arma> armas, List<String> afinidades, List<Promocion> promociones) {
    }

    private final Textos textos;
    private final Repositorios repos;
    private final Ciclo ciclo;
    private final VentanaPrincipal ventana;
    private Preferencias preferencias;

    public ControladorPrincipal(Textos textos, Preferencias preferencias, Repositorios repos, Ciclo ciclo) {
        this.textos = textos;
        this.preferencias = preferencias;
        this.repos = repos;
        this.ciclo = ciclo;
        this.ventana = new VentanaPrincipal(textos, preferencias.tema());

        new ControladorClases(this, ventana.clases(), repos.clases());
        new ControladorPersonajes(this, ventana.personajes(), repos.personajes());
        new ControladorUtiles(this, ventana.utiles(), repos.utiles());
        new ControladorAfinidades(this, ventana.afinidades(), repos.afinidades());

        ventana.selectorTema().addActionListener(e -> cambiarTema((Tema) ventana.selectorTema().getSelectedItem()));
        ventana.botonIdioma().addActionListener(e -> cambiarIdioma());
        ventana.botonAyuda().addActionListener(e -> DialogoAyuda.abrir(ventana, textos));
        ventana.menuAyuda().addActionListener(e -> DialogoAyuda.abrir(ventana, textos));
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ciclo.salir();
            }
        });
    }

    /** Muestra la ventana y carga todas las tablas en segundo plano. */
    public void mostrar() {
        ventana.setVisible(true);
        estado(Texto.CARGANDO);
        Utilidades.enSegundoPlano(
                () -> new DatosIniciales(repos.clases().listar(), repos.personajes().listar(),
                        repos.utiles().listarObjetos(), repos.utiles().listarArmas(),
                        repos.afinidades().listarAfinidades(), repos.afinidades().listarPromociones()),
                this::pintarDatosIniciales,
                error -> fallo(Texto.ERROR_INICIALIZAR, error));
    }

    private void pintarDatosIniciales(DatosIniciales datos) {
        ventana.clases().modelo().reemplazar(datos.clases());
        ventana.personajes().modelo().reemplazar(datos.personajes());
        ventana.utiles().modeloObjetos().reemplazar(datos.objetos());
        ventana.utiles().modeloArmas().reemplazar(datos.armas());
        ventana.afinidades().modeloAfinidades().reemplazar(datos.afinidades());
        ventana.afinidades().modeloPromociones().reemplazar(datos.promociones());
        clasesCambiadas();
        afinidadesCambiadas();
        estado(Texto.BD_CARGADA_CREADA);
    }

    // ------------------------------------------------------------------ coordinación entre pestañas

    /** Propaga la lista de clases a los desplegables de Personajes y Promociones. */
    void clasesCambiadas() {
        final List<String> nombres = nombres(ventana.clases().modelo(), Clase::nombre);
        ventana.personajes().fijarClases(nombres);
        ventana.afinidades().fijarClases(nombres);
    }

    /** Propaga la lista de afinidades al desplegable de Personajes. */
    void afinidadesCambiadas() {
        ventana.personajes().fijarAfinidades(nombres(ventana.afinidades().modeloAfinidades(), s -> s));
    }

    /** Quita de la tabla los personajes borrados en cascada por la BD. */
    void personajesBorradosEnCascada(java.util.function.Predicate<Personaje> criterio) {
        ventana.personajes().modelo().eliminarSi(criterio);
    }

    /** Quita de la tabla las promociones borradas en cascada al eliminar una clase. */
    void promocionesBorradasEnCascada(String clase) {
        ventana.afinidades().modeloPromociones()
                .eliminarSi(p -> p.basica().equals(clase) || p.promocionada().equals(clase));
    }

    /** Clase por nombre a partir de la tabla en memoria (sin consulta a la BD). */
    Clase clase(String nombre) {
        final ModeloTabla<Clase> modelo = ventana.clases().modelo();
        final int i = modelo.indiceDe(c -> c.nombre().equals(nombre));
        return i < 0 ? null : modelo.fila(i);
    }

    private static <T> List<String> nombres(ModeloTabla<T> modelo, java.util.function.Function<T, String> nombre) {
        final int total = modelo.getRowCount();
        final List<String> lista = new ArrayList<>(total);
        for (int i = 0; i < total; i++) {
            lista.add(nombre.apply(modelo.fila(i)));
        }
        return lista;
    }

    // ------------------------------------------------------------------ tema e idioma

    private void cambiarTema(Tema tema) {
        if (tema == null || tema == preferencias.tema()) {
            return;
        }
        Utilidades.instalarLookAndFeel(tema.crearLookAndFeel(), true);
        preferencias = preferencias.conTema(tema);
        ciclo.cambiarPreferencias(preferencias, false);
    }

    private void cambiarIdioma() {
        final Idioma elegido = Utilidades.elegir(ventana, textos.get(Texto.CAMBIAR_IDIOMA),
                textos.get(Texto.SELECCIONE_IDIOMA), Idioma.values(), textos.idioma());
        if (elegido == null || elegido == textos.idioma()) {
            return;
        }
        final Textos nuevos = new Textos(elegido);
        Utilidades.info(ventana, nuevos.get(Texto.MENSAJE), nuevos.formato(Texto.IDIOMA_CAMBIADO, elegido.nombreNativo()));
        // Antes se guardaba el idioma y se cerraba la aplicación con System.exit; ahora se reconstruye
        // la ventana en caliente con los nuevos textos.
        ciclo.cambiarPreferencias(preferencias.conIdioma(elegido), true);
    }

    // ------------------------------------------------------------------ servicios para las pestañas

    Textos textos() {
        return textos;
    }

    VentanaPrincipal ventana() {
        return ventana;
    }

    void estado(Texto mensaje) {
        ventana.mostrarEstado(textos.get(mensaje), false);
    }

    void aviso(Texto mensaje) {
        Utilidades.aviso(ventana, textos.get(Texto.ADVERTENCIA), textos.get(mensaje));
    }

    /** Pide confirmación de borrado mostrando el nombre del registro. */
    boolean confirmarBorrado(String nombre, boolean enCascada) {
        final boolean si = Utilidades.confirmar(ventana, textos.get(Texto.ADVERTENCIA),
                textos.formato(enCascada ? Texto.CONFIRMAR_BORRADO_CASCADA : Texto.CONFIRMAR_BORRADO, nombre));
        if (!si) {
            estado(Texto.BORRADO_CANCELADO);
        }
        return si;
    }

    /** Muestra un error de base de datos al usuario y lo registra con su causa. */
    void fallo(Texto mensaje, Throwable causa) {
        LOG.log(System.Logger.Level.WARNING, textos.get(mensaje), causa);
        ventana.mostrarEstado(textos.get(mensaje), true);
        Utilidades.error(ventana, textos.get(Texto.MENSAJE), textos.get(mensaje) + "\n\n" + causa.getMessage());
    }

    /** Ejecuta una escritura en segundo plano y, al terminar, actualiza la vista en el EDT. */
    void escribir(Utilidades.Tarea tarea, Runnable alTerminar, Texto exito, Texto error) {
        Utilidades.enSegundoPlano(tarea, () -> {
            alTerminar.run();
            estado(exito);
        }, causa -> fallo(error, causa));
    }

    /** Si no hay fila seleccionada avisa al usuario y devuelve {@code -1}. */
    int filaSeleccionada(javax.swing.JTable tabla) {
        final int fila = Utilidades.filaSeleccionada(tabla);
        if (fila < 0) {
            aviso(Texto.SELECCIONE_FILA);
        }
        return fila;
    }

    /** Variante genérica para no repetir «obtener fila + comprobar + leer del modelo». */
    <T> void conSeleccion(javax.swing.JTable tabla, ModeloTabla<T> modelo, Consumer<T> accion) {
        final int fila = filaSeleccionada(tabla);
        if (fila >= 0) {
            accion.accept(modelo.fila(fila));
        }
    }

    /** Cierra la ventana liberando listeners y recursos nativos. */
    public void liberar() {
        ventana.liberar();
    }
}
