package com.tacticianwars.controlador;

import com.tacticianwars.datos.RepositorioClases;
import com.tacticianwars.i18n.Texto;
import com.tacticianwars.modelo.Clase;
import com.tacticianwars.modelo.Estadistica;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.vista.DialogoModificarClase;
import com.tacticianwars.vista.PanelClases;

/** Controlador de la pestaña «Clases» (antes repartido entre Controlador, ControlClase y OperMIB). */
final class ControladorClases {

    private final ControladorPrincipal principal;
    private final PanelClases vista;
    private final RepositorioClases repo;

    ControladorClases(ControladorPrincipal principal, PanelClases vista, RepositorioClases repo) {
        this.principal = principal;
        this.vista = vista;
        this.repo = repo;
        vista.botonAgregar().addActionListener(e -> agregar());
        vista.botonModificar().addActionListener(e -> modificar());
        vista.botonBorrar().addActionListener(e -> borrar());
    }

    private void agregar() {
        final Clase clase = vista.leerFormulario();
        if (Utilidades.estaVacio(clase.nombre())) {
            principal.aviso(Texto.RELLENE_CAMPOS);
            return;
        }
        if (!validar(clase)) {
            return;
        }
        principal.escribir(() -> repo.insertar(clase), () -> {
            vista.modelo().agregar(clase);
            principal.clasesCambiadas();
            vista.limpiarFormulario();
        }, Texto.EXITO_INSERTAR, Texto.ERROR_INSERTAR);
    }

    private void modificar() {
        principal.conSeleccion(vista.tabla(), vista.modelo(), actual ->
                DialogoModificarClase.editar(principal.ventana(), principal.textos(), actual).ifPresent(nueva ->
                        principal.escribir(() -> repo.actualizar(nueva), () -> {
                            final int fila = vista.modelo().indiceDe(c -> c.nombre().equals(nueva.nombre()));
                            if (fila >= 0) {
                                vista.modelo().actualizar(fila, nueva);
                            }
                        }, Texto.EXITO_MODIFICAR, Texto.ERROR_CONECTAR)));
    }

    private void borrar() {
        principal.conSeleccion(vista.tabla(), vista.modelo(), clase -> {
            final String nombre = clase.nombre();
            if (!principal.confirmarBorrado(nombre, true)) {
                return;
            }
            principal.escribir(() -> repo.eliminar(nombre), () -> {
                vista.modelo().eliminarSi(c -> c.nombre().equals(nombre));
                principal.personajesBorradosEnCascada(p -> p.clase().equals(nombre));
                principal.promocionesBorradasEnCascada(nombre);
                principal.clasesCambiadas();
            }, Texto.EXITO_BORRAR, Texto.ERROR_BORRAR);
        });
    }

    /** Valida que ningún máximo sea inferior a su base (lo exige un CHECK de la tabla Clases). */
    private boolean validar(Clase clase) {
        final Estadistica invalida = clase.primeraMaximoInvalido();
        if (invalida == null) {
            return true;
        }
        Utilidades.aviso(principal.ventana(), principal.textos().get(Texto.ADVERTENCIA),
                principal.textos().formato(Texto.MAX_MENOR_BASE, principal.textos().get(invalida.texto())));
        return false;
    }
}
