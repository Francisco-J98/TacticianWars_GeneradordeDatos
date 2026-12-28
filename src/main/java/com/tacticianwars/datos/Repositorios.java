package com.tacticianwars.datos;

/**
 * Agrupa la base de datos y sus repositorios. Es el único objeto que posee la conexión y la cierra
 * al terminar la aplicación.
 */
public record Repositorios(BaseDatos bd, RepositorioClases clases, RepositorioPersonajes personajes,
                           RepositorioUtiles utiles, RepositorioAfinidades afinidades) implements AutoCloseable {

    public static Repositorios abrir(String urlJdbc) {
        final BaseDatos bd = BaseDatos.abrir(urlJdbc);
        return new Repositorios(bd, new RepositorioClases(bd), new RepositorioPersonajes(bd),
                new RepositorioUtiles(bd), new RepositorioAfinidades(bd));
    }

    @Override
    public void close() {
        bd.close();
    }
}
