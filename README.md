# Tactician's Wars: Generador de Datos (v2.0.0)

Editor de datos (clases, personajes, objetos/armas, afinidades y promociones) para el motor
*Tactician's Wars*. Migrado desde Eclipse + WindowBuilder a **IntelliJ IDEA + Maven + JDK 25 (LTS)**,
con interfaz Swing 100 % programática, **FlatLaf** y **MigLayout**.

## Requisitos

| Herramienta  | Versión                              |
|--------------|--------------------------------------|
| JDK          | 25 (último LTS). Temurin, Zulu u Oracle |
| Maven        | 3.9 o superior (IntelliJ ya lo incluye) |
| IntelliJ IDEA| 2025.x o posterior (Community vale)  |

> ¿Solo tienes JDK 21? Compila con `mvn -Djava.version=21 package`. El código no usa nada
> posterior a Java 21.

## Importar en IntelliJ IDEA

1. `File > Open…` y selecciona **la carpeta que contiene `pom.xml`**. IntelliJ detecta Maven solo.
2. `File > Project Structure > Project > SDK`: elige JDK 25 (si no lo tienes: *Download JDK…*).
3. Arriba a la derecha, en el selector de ejecución, aparecen ya dos configuraciones compartidas
   (carpeta `.run/`):
   - **TacticianWars**: arranque normal.
   - **TacticianWars (desarrollo)**: igual, pero se salta la pregunta «Soy un Ser Humano».
4. Pulsa ▶.

Ambas configuraciones llevan la opción de VM `--enable-native-access=ALL-UNNAMED`. Desde JDK 24, Java avisa
cuando una librería carga código nativo con `System.load`. Aquí lo hacen dos: **FlatLaf** (para la barra de
título y los bordes nativos de Windows/macOS) y **sqlite-jdbc** (el motor SQLite). El aviso es inofensivo,
pero una versión futura de Java lo bloqueará, así que el permiso se concede explícitamente:

| Forma de ejecutar | Dónde está el permiso |
|---|---|
| IntelliJ (configuraciones de `.run/`) | Opción de VM `--enable-native-access=ALL-UNNAMED` |
| `mvn exec:exec` | `exec-maven-plugin` en el `pom.xml` |
| `mvn test` | `argLine` de `maven-surefire-plugin` |
| `java -jar …-all.jar` | Manifest `Enable-Native-Access: ALL-UNNAMED` (no hace falta ningún flag) |

Si creas tu propia configuración de IntelliJ (por ejemplo, con el ▶ junto a `main`), añade la opción a mano en
*Run > Edit Configurations > Modify options > Add VM options*:
```
--enable-native-access=ALL-UNNAMED
```
Otras propiedades opcionales: `-Dtw.sinVerificacion=true` (salta la verificación) y
`-Dtw.bd=/ruta/TacticianWars.db` (usa otra base de datos).

El *working directory* por defecto de IntelliJ es la raíz del proyecto, donde está
`TacticianWars.db` (tu base de datos original, copiada sin cambios).

## Línea de comandos

```bash
mvn verify                       # compila y pasa los 13 tests (usan una copia de la BD real)
mvn exec:exec                    # arranca la aplicación
mvn package                      # genera target/tactician-wars-generador-2.0.0-all.jar
java -jar target/tactician-wars-generador-2.0.0-all.jar
```

## Estructura

```
TacticianWars/
├── .run/                        Configuraciones de ejecución de IntelliJ (compartidas)
├── pom.xml                         Maven: JDK 25, FlatLaf 3.8, MigLayout 11.5, sqlite-jdbc 3.54
├── TacticianWars.db                Base de datos (la tuya, intacta)
├── README.md / MIGRACION.md        Este fichero / informe detallado de la migración
└── src/
    ├── main/java/com/tacticianwars/
    │   ├── Principal.java          Punto de entrada (crea la UI en el EDT)
    │   ├── app/                    Ciclo de vida: arranque, cambio de idioma en caliente, cierre
    │   ├── config/                 parametros.conf (idioma + tema) y temas FlatLaf
    │   ├── controlador/            Un controlador por pestaña + el principal (MVP ligero)
    │   ├── datos/                  SQLite: conexión única, SQL parametrizado, repositorios
    │   ├── i18n/                   Idioma, claves de texto (enum) y catálogo inmutable
    │   ├── modelo/                 Records inmutables: Clase, Personaje, Arma, Objeto, Stats…
    │   ├── util/Utilidades.java    Helpers transversales (hilos, Swing, diálogos, recursos)
    │   └── vista/                  Ventana, pestañas, diálogos y editores reutilizables
    ├── main/resources/
    │   ├── i18n/textos*.properties Textos ES (base), EN y FR
    │   ├── ayuda/                  Páginas HTML de ayuda (las originales)
    │   ├── fuentes/                Fuentes TTF del juego
    │   └── graficos/               Iconos e imágenes
    └── test/                       JUnit 6: i18n, preferencias y repositorios
```

## Datos del usuario (sin cambios respecto a la versión Eclipse)

- `~/parametros.conf`: misma clave `Idioma` (0 = ES, 1 = EN, 2 = FR); se añade `Tema`.
- `~/ClasesGenericas/<Clase>.png`: imagen opcional que aparece en «Ver estadísticas».
