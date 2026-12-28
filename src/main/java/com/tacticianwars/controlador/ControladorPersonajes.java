package com.tacticianwars.controlador;

import com.tacticianwars.datos.RepositorioPersonajes;
import com.tacticianwars.i18n.Texto;
import com.tacticianwars.modelo.Clase;
import com.tacticianwars.modelo.Personaje;
import com.tacticianwars.modelo.Stats;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.vista.DialogoEstadisticas;
import com.tacticianwars.vista.DialogoModificarPersonaje;
import com.tacticianwars.vista.PanelPersonajes;

import java.nio.file.Path;

/** Controlador de la pestaña «Personajes» (antes Controlador, ControlPersonaje y OperMIB2). */
final class ControladorPersonajes {

    /** Carpeta de imágenes de clase, igual que en el original: {@code ~/ClasesGenericas/<Clase>.png}. */
    private static final Path CARPETA_IMAGENES = Path.of(System.getProperty("user.home"), "ClasesGenericas");

    private final ControladorPrincipal principal;
    private final PanelPersonajes vista;
    private final RepositorioPersonajes repo;

    ControladorPersonajes(ControladorPrincipal principal, PanelPersonajes vista, RepositorioPersonajes repo) {
        this.principal = principal;
        this.vista = vista;
        this.repo = repo;
        vista.botonAgregar().addActionListener(e -> agregar());
        vista.botonModificar().addActionListener(e -> modificar());
        vista.botonBorrar().addActionListener(e -> borrar());
        vista.botonVerEstadisticas().addActionListener(e -> verEstadisticas());
    }

    private void agregar() {
        if (Utilidades.estaVacio(vista.nombre()) || vista.sexo() == null
                || Utilidades.algunoVacio(vista.claseSeleccionada(), vista.afinidadSeleccionada())) {
            principal.aviso(Texto.RELLENE_CAMPOS);
            return;
        }
        final Personaje personaje = vista.leerFormulario();
        principal.escribir(() -> repo.insertar(personaje), () -> {
            vista.modelo().agregar(personaje);
            vista.limpiarFormulario();
        }, Texto.EXITO_INSERTAR, Texto.ERROR_INSERTAR);
    }

    private void modificar() {
        principal.conSeleccion(vista.tabla(), vista.modelo(), actual ->
                DialogoModificarPersonaje.editar(principal.ventana(), principal.textos(), actual).ifPresent(nuevo ->
                        principal.escribir(() -> repo.actualizar(nuevo), () -> {
                            final int fila = vista.modelo().indiceDe(p -> p.nombre().equals(nuevo.nombre()));
                            if (fila >= 0) {
                                vista.modelo().actualizar(fila, nuevo);
                            }
                        }, Texto.EXITO_MODIFICAR, Texto.ERROR_CONECTAR)));
    }

    private void borrar() {
        principal.conSeleccion(vista.tabla(), vista.modelo(), personaje -> {
            final String nombre = personaje.nombre();
            if (!principal.confirmarBorrado(nombre, false)) {
                return;
            }
            principal.escribir(() -> repo.eliminar(nombre),
                    () -> vista.modelo().eliminarSi(p -> p.nombre().equals(nombre)),
                    Texto.EXITO_BORRAR, Texto.ERROR_BORRAR);
        });
    }

    /**
     * Los máximos se toman de la clase ya cargada en memoria (el original lanzaba otra consulta SQL
     * concatenando el nombre). La imagen de la clase se lee del disco en un hilo virtual.
     */
    private void verEstadisticas() {
        principal.conSeleccion(vista.tabla(), vista.modelo(), personaje -> {
            final Clase clase = principal.clase(personaje.clase());
            final Stats maximos = clase == null ? personaje.base() : clase.maximo();
            final Path imagen = CARPETA_IMAGENES.resolve(personaje.clase() + ".png");
            Utilidades.enSegundoPlano(() -> Utilidades.imagenFichero(imagen),
                    img -> DialogoEstadisticas.abrir(principal.ventana(), principal.textos(), personaje, maximos, img),
                    error -> DialogoEstadisticas.abrir(principal.ventana(), principal.textos(), personaje, maximos, null));
        });
    }
}
