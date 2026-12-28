package com.tacticianwars.controlador;

import com.tacticianwars.datos.RepositorioUtiles;
import com.tacticianwars.i18n.Texto;
import com.tacticianwars.modelo.Arma;
import com.tacticianwars.modelo.Objeto;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.vista.PanelUtiles;

/** Controlador de la pestaña «Objetos y Armas» (antes Controlador y OperMIB3). */
final class ControladorUtiles {

    private final ControladorPrincipal principal;
    private final PanelUtiles vista;
    private final RepositorioUtiles repo;

    ControladorUtiles(ControladorPrincipal principal, PanelUtiles vista, RepositorioUtiles repo) {
        this.principal = principal;
        this.vista = vista;
        this.repo = repo;
        vista.botonAgregar().addActionListener(e -> agregar());
        vista.botonBorrarObjeto().addActionListener(e -> borrarObjeto());
        vista.botonBorrarArma().addActionListener(e -> borrarArma());
    }

    private void agregar() {
        if (Utilidades.estaVacio(vista.nombre())) {
            principal.aviso(Texto.RELLENE_NOMBRE);
            return;
        }
        if (vista.esArma()) {
            final Arma arma = vista.leerArma();
            principal.escribir(() -> repo.insertar(arma), () -> {
                vista.modeloArmas().agregar(arma);
                vista.limpiarFormulario();
            }, Texto.EXITO_INSERTAR, Texto.ERROR_INSERTAR);
        } else {
            final Objeto objeto = vista.leerObjeto();
            principal.escribir(() -> repo.insertar(objeto), () -> {
                vista.modeloObjetos().agregar(objeto);
                vista.limpiarFormulario();
            }, Texto.EXITO_INSERTAR, Texto.ERROR_INSERTAR);
        }
    }

    private void borrarObjeto() {
        principal.conSeleccion(vista.tablaObjetos(), vista.modeloObjetos(), objeto -> {
            final String nombre = objeto.nombre();
            if (principal.confirmarBorrado(nombre, false)) {
                principal.escribir(() -> repo.eliminarObjeto(nombre),
                        () -> vista.modeloObjetos().eliminarSi(o -> o.nombre().equals(nombre)),
                        Texto.EXITO_BORRAR, Texto.ERROR_BORRAR);
            }
        });
    }

    private void borrarArma() {
        principal.conSeleccion(vista.tablaArmas(), vista.modeloArmas(), arma -> {
            final String nombre = arma.nombre();
            if (principal.confirmarBorrado(nombre, false)) {
                principal.escribir(() -> repo.eliminarArma(nombre),
                        () -> vista.modeloArmas().eliminarSi(a -> a.nombre().equals(nombre)),
                        Texto.EXITO_BORRAR, Texto.ERROR_BORRAR);
            }
        });
    }
}
