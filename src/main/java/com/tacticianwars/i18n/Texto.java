package com.tacticianwars.i18n;

/**
 * Claves de todos los textos visibles. Sustituye a las cuatro clases {@code Constantes*} del proyecto
 * original (más de 1.800 líneas de getters duplicados por idioma). Cada constante se resuelve en
 * {@code i18n/textos_xx.properties}.
 */
public enum Texto {
    // Títulos
    TITULO_APP,
    TITULO_MOD_PERSONAJE,
    TITULO_MOD_CLASE,
    TAB_CLASES,
    TAB_PERSONAJES,
    TAB_UTILES,
    TAB_AFINIDADES,

    // Etiquetas generales
    BASE,
    PROMOCIONADA,
    CRECIMIENTO,
    MAXIMO,
    NIVEL,
    NOMBRE,
    AFINIDAD,
    SEXO,
    LORD,
    CLASE,
    HOMBRE,
    MUJER,
    ESTADISTICAS,
    NIVELES_ARMA,
    PROMOCIONES,
    PROMOCIONA_A,
    DESC_CLASE,
    DESC_PERSONAJE,

    // Estadísticas
    PV,
    ATA,
    MAG,
    HAB,
    VEL,
    SUE,
    DEF,
    RES,
    MOV,
    CON,

    // Útiles
    OBJETO,
    ARMA,
    TIPO,
    TIPO_ARMA,
    USOS,
    PRECIO_USO,
    PRECIO,
    RANGO,
    ALCANCE,
    PODER,
    GOLPE,
    CRITICO,

    // Tipos de arma (nombre completo y abreviatura de columna)
    ARMA_ESPADA,
    ARMA_LANZA,
    ARMA_HACHA,
    ARMA_ARCO,
    ARMA_ANIMA,
    ARMA_LUZ,
    ARMA_OSCURIDAD,
    ARMA_BASTON,
    ABR_ESPADA,
    ABR_LANZA,
    ABR_HACHA,
    ABR_ARCO,
    ABR_ANIMA,
    ABR_LUZ,
    ABR_OSCURIDAD,
    ABR_BASTON,

    // Botones
    AGREGAR,
    ACTUALIZAR,
    ELIMINAR,
    CANCELAR,
    BORRAR_CLASE,
    MODIFICAR_CLASE,
    BORRAR_PERSONAJE,
    MODIFICAR_PERSONAJE,
    VER_ESTADISTICAS,
    CAMBIAR_IDIOMA,
    AYUDA,

    // Apariencia
    TEMA,
    TEMA_CLARO,
    TEMA_OSCURO,
    TEMA_MAC_CLARO,
    TEMA_MAC_OSCURO,

    // Textos informativos
    MENSAJE_CLASES,
    MENSAJE_PERSONAJES,
    MENSAJE_UTILES,
    MENSAJE,
    ADVERTENCIA,
    CARGANDO,

    // Resultados de operaciones
    EXITO_INSERTAR,
    EXITO_MODIFICAR,
    EXITO_BORRAR,
    ERROR_INSERTAR,
    ERROR_CONECTAR,
    ERROR_BORRAR,
    ERROR_INICIALIZAR,
    BD_CARGADA_CREADA,

    // Verificación de acceso
    FRASE_HUMANO,
    PEDIR_FRASE,
    INTRUSO,
    SEGURO,
    ULTIMO_PASO,
    BIENVENIDO,
    CIERRE_SEGURIDAD,
    CONTRASENA_INCORRECTA,

    // Validaciones y diálogos
    SELECCIONE_FILA,
    RELLENE_NOMBRE,
    RELLENE_CAMPOS,
    MAX_MENOR_BASE,
    OPERACION_CANCELADA,
    CONFIRMAR_BORRADO,
    CONFIRMAR_BORRADO_CASCADA,
    BORRADO_CANCELADO,
    SELECCIONE_IDIOMA,
    IDIOMA_CAMBIADO
}
