package com.tacticianwars.controlador;

import com.tacticianwars.datos.RepositorioAfinidades;
import com.tacticianwars.i18n.Texto;
import com.tacticianwars.modelo.Promocion;
import com.tacticianwars.util.Utilidades;
import com.tacticianwars.vista.PanelAfinidades;

/** Controlador de la pestaña «Afinidades y Promociones» (antes Controlador, OperMIB4 y OperMIB5). */
final class ControladorAfinidades {

    private final ControladorPrincipal principal;
    private final PanelAfinidades vista;
    private final RepositorioAfinidades repo;

    ControladorAfinidades(ControladorPrincipal principal, PanelAfinidades vista, RepositorioAfinidades repo) {
        this.principal = principal;
        this.vista = vista;
        this.repo = repo;
        vista.botonAgregarAfinidad().addActionListener(e -> agregarAfinidad());
        vista.botonBorrarAfinidad().addActionListener(e -> borrarAfinidad());
        vista.botonAgregarPromocion().addActionListener(e -> agregarPromocion());
        vista.botonBorrarPromocion().addActionListener(e -> borrarPromocion());
    }

    private void agregarAfinidad() {
        final String nombre = vista.nombreAfinidad();
        if (Utilidades.estaVacio(nombre)) {
            principal.aviso(Texto.RELLENE_CAMPOS);
            return;
        }
        principal.escribir(() -> repo.insertarAfinidad(nombre), () -> {
            vista.modeloAfinidades().agregar(nombre);
            principal.afinidadesCambiadas();
            vista.limpiarAfinidad();
        }, Texto.EXITO_INSERTAR, Texto.ERROR_INSERTAR);
    }

    private void borrarAfinidad() {
        principal.conSeleccion(vista.tablaAfinidades(), vista.modeloAfinidades(), nombre -> {
            if (!principal.confirmarBorrado(nombre, true)) {
                return;
            }
            principal.escribir(() -> repo.eliminarAfinidad(nombre), () -> {
                vista.modeloAfinidades().eliminarSi(nombre::equals);
                principal.personajesBorradosEnCascada(p -> p.afinidad().equals(nombre));
                principal.afinidadesCambiadas();
            }, Texto.EXITO_BORRAR, Texto.ERROR_BORRAR);
        });
    }

    private void agregarPromocion() {
        final String base = vista.claseBase();
        final String promocionada = vista.clasePromocionada();
        if (Utilidades.algunoVacio(base, promocionada)) {
            principal.aviso(Texto.RELLENE_CAMPOS);
            return;
        }
        final Promocion promocion = new Promocion(base, promocionada);
        principal.escribir(() -> repo.insertarPromocion(promocion),
                () -> vista.modeloPromociones().agregar(promocion),
                Texto.EXITO_INSERTAR, Texto.ERROR_INSERTAR);
    }

    private void borrarPromocion() {
        principal.conSeleccion(vista.tablaPromociones(), vista.modeloPromociones(), promocion -> {
            final String base = promocion.basica();
            if (principal.confirmarBorrado(base + " → " + promocion.promocionada(), false)) {
                principal.escribir(() -> repo.eliminarPromocion(base),
                        () -> vista.modeloPromociones().eliminarSi(p -> p.basica().equals(base)),
                        Texto.EXITO_BORRAR, Texto.ERROR_BORRAR);
            }
        });
    }
}
