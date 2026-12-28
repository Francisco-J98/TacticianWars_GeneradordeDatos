package com.tacticianwars.vista;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Modelo de tabla genérico de solo lectura respaldado por una lista de objetos inmutables.
 * <p>
 * Sustituye a {@code DefaultTableModel}, que guarda cada fila como {@code Vector<Object>}
 * sincronizado y obligaba a construir un {@code Object[]} con todos los valores ya «boxeados» en
 * cada inserción. Aquí cada fila es el propio record del modelo y las celdas se leen bajo demanda.
 * Además las celdas ya no son editables: en el original se podían modificar en la tabla sin que el
 * cambio llegara a la base de datos.
 */
public final class ModeloTabla<T> extends AbstractTableModel {

    /** Definición de una columna: título, tipo (para alinear y ordenar bien) y extractor. */
    public record Columna<T>(String titulo, Class<?> tipo, Function<? super T, ?> valor) {

        public static <T> Columna<T> texto(String titulo, Function<? super T, String> valor) {
            return new Columna<>(titulo, String.class, valor);
        }

        public static <T> Columna<T> entero(String titulo, Function<? super T, Integer> valor) {
            return new Columna<>(titulo, Integer.class, valor);
        }
    }

    private final List<Columna<T>> columnas;
    private final ArrayList<T> filas = new ArrayList<>(64);

    public ModeloTabla(List<Columna<T>> columnas) {
        this.columnas = List.copyOf(columnas);
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.size();
    }

    @Override
    public String getColumnName(int columna) {
        return columnas.get(columna).titulo();
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return columnas.get(columna).tipo();
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        return columnas.get(columna).valor().apply(filas.get(fila));
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }

    public T fila(int indice) {
        return filas.get(indice);
    }

    /** Sustituye todo el contenido con una sola notificación a la vista. */
    public void reemplazar(Collection<? extends T> nuevas) {
        filas.clear();
        filas.ensureCapacity(nuevas.size());
        filas.addAll(nuevas);
        fireTableDataChanged();
    }

    public void agregar(T fila) {
        filas.add(fila);
        final int indice = filas.size() - 1;
        fireTableRowsInserted(indice, indice);
    }

    public void actualizar(int indice, T fila) {
        filas.set(indice, fila);
        fireTableRowsUpdated(indice, indice);
    }

    public void eliminar(int indice) {
        filas.remove(indice);
        fireTableRowsDeleted(indice, indice);
    }

    /** Elimina todas las filas que cumplan el criterio, recorriendo hacia atrás (sin copias). */
    public void eliminarSi(Predicate<? super T> criterio) {
        for (int i = filas.size() - 1; i >= 0; i--) {
            if (criterio.test(filas.get(i))) {
                filas.remove(i);
                fireTableRowsDeleted(i, i);
            }
        }
    }

    /** Índice de la primera fila que cumple el criterio, o {@code -1}. */
    public int indiceDe(Predicate<? super T> criterio) {
        for (int i = 0, n = filas.size(); i < n; i++) {
            if (criterio.test(filas.get(i))) {
                return i;
            }
        }
        return -1;
    }
}
