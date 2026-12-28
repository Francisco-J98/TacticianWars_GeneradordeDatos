package com.tacticianwars.datos;

import com.tacticianwars.modelo.Estadistica;
import com.tacticianwars.modelo.TipoArma;

import java.util.List;

/**
 * Todas las sentencias SQL. Se construyen <b>una sola vez</b> al cargar la clase.
 * <p>
 * Todas usan parámetros {@code ?}: el original concatenaba el nombre de la clase en
 * {@code "... WHERE NombreC='" + clase + "'"}, lo que rompía con nombres con apóstrofo y permitía
 * inyección SQL.
 */
final class Sql {

    private Sql() {
        throw new AssertionError("Clase de constantes");
    }

    // ---------------------------------------------------------------- Esquema (idéntico al original)

    static final List<String> ESQUEMA = List.of(
            """
            CREATE TABLE IF NOT EXISTS Promociones(Basica VARCHAR(20) NOT NULL, Promocionada VARCHAR(20) NOT NULL, \
            FOREIGN KEY(Basica) REFERENCES Clases (NombreC), FOREIGN KEY(Promocionada) REFERENCES Clases (NombreC), \
            PRIMARY KEY(Basica))""",
            """
            CREATE TABLE IF NOT EXISTS Clases(NombreC VARCHAR(20) NOT NULL PRIMARY KEY,\
            BPV INTEGER DEFAULT 1 CHECK(BPV>=1),BATA INTEGER DEFAULT 0 CHECK(BATA>=0),BMAG INTEGER DEFAULT 0 CHECK(BMAG>=0),\
            BHAB INTEGER DEFAULT 0 CHECK(BHAB>=0),BVEL INTEGER DEFAULT 0 CHECK(BVEL>=0),BSUE INTEGER DEFAULT 0 CHECK(BSUE>=0),\
            BDEF INTEGER DEFAULT 0 CHECK(BDEF>=0),BRES INTEGER DEFAULT 0 CHECK(BRES>=0),\
            MPV INTEGER DEFAULT 1 CHECK(MPV>=BPV),MATA INTEGER DEFAULT 0 CHECK(MATA>=BATA),MMAG INTEGER DEFAULT 0 CHECK(MMAG>=BMAG),\
            MHAB INTEGER DEFAULT 0 CHECK(MHAB>=BHAB),MVEL INTEGER DEFAULT 0 CHECK(MVEL>=BVEL),MSUE INTEGER DEFAULT 0 CHECK(MSUE>=BSUE),\
            MDEF INTEGER DEFAULT 0 CHECK(MDEF>=BDEF),MRES INTEGER DEFAULT 0 CHECK(MRES>=BRES),\
            CON INTEGER DEFAULT 3 CHECK(CON>=3 & CON<=20),MOV INTEGER DEFAULT 0 CHECK(MOV>=0 & MOV <=10),\
            ESP INTEGER DEFAULT 0 CHECK(ESP>=0 & ESP<=251),LAN INTEGER DEFAULT 0 CHECK(LAN>=0 & LAN<=251),\
            HAC INTEGER DEFAULT 0 CHECK(HAC>=0 & HAC<=251),ARC INTEGER DEFAULT 0 CHECK(ARC>=0 & ARC<=251),\
            ANI INTEGER DEFAULT 0 CHECK(ANI>=0 & ANI<=251),LUZ INTEGER DEFAULT 0 CHECK(LUZ>=0 & LUZ<=251),\
            OSC INTEGER DEFAULT 0 CHECK(OSC>=0 & OSC<=251),BAS INTEGER DEFAULT 0 CHECK(BAS>=0 & BAS<=251),\
            Descripcion VARCHAR(150))""",
            "CREATE TABLE IF NOT EXISTS Afinidades(NombreA VARCHAR(20) NOT NULL PRIMARY KEY)",
            """
            CREATE TABLE IF NOT EXISTS Personajes( NombreP VARCHAR(20) NOT NULL, SEXO VARCHAR(1) NOT NULL, \
            CLASE VARCHAR(20) NOT NULL, NIVEL INTEGER NOT NULL CHECK(NIVEL >= 1 & NIVEL <= 20), \
            PV INTEGER DEFAULT 1 CHECK(PV >= 1), ATA INTEGER DEFAULT 0 CHECK(ATA >= 0), MAG INTEGER DEFAULT 0 CHECK(MAG >= 0), \
            HAB INTEGER DEFAULT 0 CHECK(HAB >= 0), VEL INTEGER DEFAULT 0 CHECK(VEL >= 0), SUE INTEGER DEFAULT 0 CHECK(SUE >= 0), \
            DEF INTEGER DEFAULT 0 CHECK(DEF >= 0), RES INTEGER DEFAULT 0 CHECK(RES >= 0), AFINIDAD VARCHAR(20) NOT NULL, \
            GPV INTEGER DEFAULT 0 CHECK(GPV >= 0 & GPV <= 100), GATA INTEGER DEFAULT 0 CHECK(GATA >= 0 & GATA <= 100), \
            GMAG INTEGER DEFAULT 0 CHECK(GMAG >= 0 & GMAG <= 100), GHAB INTEGER DEFAULT 0 CHECK(GHAB >= 0 & GHAB <= 100), \
            GVEL INTEGER DEFAULT 0 CHECK(GVEL >= 0 & GVEL <= 100), GSUE INTEGER DEFAULT 0 CHECK(GSUE >= 0 & GSUE <= 100), \
            GDEF INTEGER DEFAULT 0 CHECK(GDEF >= 0 & GDEF <= 100), GRES INTEGER DEFAULT 0 CHECK(GRES >= 0 & GRES <= 100), \
            LORD VARCHAR(1), VALORACION INTEGER DEFAULT 0, \
            ESP INTEGER DEFAULT 0 CHECK(ESP >= 0 & ESP <= 251), LAN INTEGER DEFAULT 0 CHECK(LAN >= 0 & LAN <= 251), \
            HAC INTEGER DEFAULT 0 CHECK(HAC >= 0 & HAC <= 251), ARC INTEGER DEFAULT 0 CHECK(ARC >= 0 & ARC <= 251), \
            ANI INTEGER DEFAULT 0 CHECK(ANI >= 0 & ANI <= 251), LUZ INTEGER DEFAULT 0 CHECK(LUZ >= 0 & LUZ <= 251), \
            OSC INTEGER DEFAULT 0 CHECK(OSC >= 0 & OSC <= 251), BAS INTEGER DEFAULT 0 CHECK(BAS >= 0 & BAS <= 251), \
            Descripcion VARCHAR(150), FOREIGN KEY(CLASE) REFERENCES Clases(NombreC), \
            FOREIGN KEY(AFINIDAD) REFERENCES Afinidades(NombreA), PRIMARY KEY(NombreP))""",
            """
            CREATE TABLE IF NOT EXISTS Armas (NombreAr VARCHAR(20) NOT NULL PRIMARY KEY, Usos INTEGER DEFAULT 1,\
            PrUso INTEGER,Precio INTEGER CHECK(Precio>=0),Tipo VARCHAR(20),Rango VARCHAR(1) NOT NULL,\
            Golpe INTEGER NOT NULL CHECK(Golpe>=0),Daño INTEGER NOT NULL CHECK(Daño>=0),\
            Crit INTEGER NOT NULL CHECK(Crit>=0),Alcance INTEGER NOT NULL CHECK(Alcance>=0))""",
            """
            CREATE TABLE IF NOT EXISTS Objetos (NombreO VARCHAR(20) NOT NULL PRIMARY KEY,Usos INTEGER DEFAULT 1,\
            PrUso INTEGER,Precio INTEGER DEFAULT 0)""");

    // ---------------------------------------------------------------- Clases

    static final String CLASES_LISTAR = "SELECT * FROM Clases ORDER BY rowid";
    static final String CLASES_BUSCAR = "SELECT * FROM Clases WHERE NombreC = ?";
    static final String CLASES_INSERTAR;
    static final String CLASES_ACTUALIZAR;
    static final String CLASES_BORRAR = "DELETE FROM Clases WHERE NombreC = ?";
    static final String PERSONAJES_BORRAR_POR_CLASE = "DELETE FROM Personajes WHERE CLASE = ?";
    static final String PROMOCIONES_BORRAR_POR_CLASE = "DELETE FROM Promociones WHERE Basica = ? OR Promocionada = ?";

    // ---------------------------------------------------------------- Personajes

    static final String PERSONAJES_LISTAR = "SELECT * FROM Personajes ORDER BY rowid";
    static final String PERSONAJES_INSERTAR;
    static final String PERSONAJES_ACTUALIZAR;
    static final String PERSONAJES_BORRAR = "DELETE FROM Personajes WHERE NombreP = ?";
    static final String PERSONAJES_BORRAR_POR_AFINIDAD = "DELETE FROM Personajes WHERE AFINIDAD = ?";

    // ---------------------------------------------------------------- Objetos y armas

    static final String OBJETOS_LISTAR = "SELECT * FROM Objetos ORDER BY rowid";
    static final String OBJETOS_INSERTAR = "INSERT INTO Objetos (NombreO,Usos,PrUso,Precio) VALUES(?,?,?,?)";
    static final String OBJETOS_BORRAR = "DELETE FROM Objetos WHERE NombreO = ?";
    static final String ARMAS_LISTAR = "SELECT * FROM Armas ORDER BY rowid";
    static final String ARMAS_INSERTAR =
            "INSERT INTO Armas (NombreAr,Usos,PrUso,Precio,Tipo,Rango,Golpe,Daño,Crit,Alcance) VALUES(?,?,?,?,?,?,?,?,?,?)";
    static final String ARMAS_BORRAR = "DELETE FROM Armas WHERE NombreAr = ?";

    // ---------------------------------------------------------------- Afinidades y promociones

    static final String AFINIDADES_LISTAR = "SELECT NombreA FROM Afinidades ORDER BY rowid";
    static final String AFINIDADES_INSERTAR = "INSERT INTO Afinidades (NombreA) VALUES(?)";
    static final String AFINIDADES_BORRAR = "DELETE FROM Afinidades WHERE NombreA = ?";
    static final String PROMOCIONES_LISTAR = "SELECT * FROM Promociones ORDER BY rowid";
    static final String PROMOCIONES_INSERTAR = "INSERT INTO Promociones (Basica,Promocionada) VALUES(?,?)";
    static final String PROMOCIONES_BORRAR = "DELETE FROM Promociones WHERE Basica = ?";

    // ---------------------------------------------------------------- Nombres de columna precalculados
    // Indexados por ordinal(): el mapeo de cada fila no concatena ni un solo String.

    static final String[] COL_BASE_CLASE = new String[Estadistica.TOTAL];
    static final String[] COL_MAXIMO_CLASE = new String[Estadistica.TOTAL];
    static final String[] COL_BASE_PERSONAJE = new String[Estadistica.TOTAL];
    static final String[] COL_CRECIMIENTO_PERSONAJE = new String[Estadistica.TOTAL];
    static final String[] COL_ARMAS = new String[TipoArma.TOTAL];

    static {
        for (Estadistica e : Estadistica.VALORES) {
            COL_BASE_CLASE[e.ordinal()] = e.columnaBaseClase();
            COL_MAXIMO_CLASE[e.ordinal()] = e.columnaMaximoClase();
            COL_BASE_PERSONAJE[e.ordinal()] = e.columnaBasePersonaje();
            COL_CRECIMIENTO_PERSONAJE[e.ordinal()] = e.columnaCrecimientoPersonaje();
        }
        for (TipoArma t : TipoArma.VALORES) {
            COL_ARMAS[t.ordinal()] = t.columna();
        }

        // Un único StringBuilder reutilizado para generar las sentencias largas.
        final StringBuilder sb = new StringBuilder(512);

        // INSERT Clases: NombreC, B*, M*, CON, MOV, armas, Descripcion
        sb.append("INSERT INTO Clases(NombreC");
        for (Estadistica e : Estadistica.VALORES) {
            sb.append(',').append(e.columnaBaseClase());
        }
        for (Estadistica e : Estadistica.VALORES) {
            sb.append(',').append(e.columnaMaximoClase());
        }
        sb.append(",CON,MOV");
        for (TipoArma t : TipoArma.VALORES) {
            sb.append(',').append(t.columna());
        }
        sb.append(",Descripcion) VALUES(");
        marcadores(sb, 1 + Estadistica.TOTAL * 2 + 2 + TipoArma.TOTAL + 1);
        CLASES_INSERTAR = sb.toString();

        // UPDATE Clases: B*, M*, CON, MOV, armas, Descripcion WHERE NombreC
        sb.setLength(0);
        sb.append("UPDATE Clases SET ");
        for (Estadistica e : Estadistica.VALORES) {
            sb.append(e.columnaBaseClase()).append(" = ?,");
        }
        for (Estadistica e : Estadistica.VALORES) {
            sb.append(e.columnaMaximoClase()).append(" = ?,");
        }
        sb.append("CON = ?,MOV = ?,");
        for (TipoArma t : TipoArma.VALORES) {
            sb.append(t.columna()).append(" = ?,");
        }
        sb.append("Descripcion = ? WHERE NombreC = ?");
        CLASES_ACTUALIZAR = sb.toString();

        // INSERT Personajes (mismo orden de columnas que el original)
        sb.setLength(0);
        sb.append("INSERT INTO Personajes (NombreP,SEXO,CLASE,NIVEL");
        for (Estadistica e : Estadistica.VALORES) {
            sb.append(',').append(e.columnaBasePersonaje());
        }
        sb.append(",AFINIDAD");
        for (Estadistica e : Estadistica.VALORES) {
            sb.append(',').append(e.columnaCrecimientoPersonaje());
        }
        sb.append(",LORD,VALORACION");
        for (TipoArma t : TipoArma.VALORES) {
            sb.append(',').append(t.columna());
        }
        sb.append(",Descripcion) VALUES(");
        marcadores(sb, 4 + Estadistica.TOTAL + 1 + Estadistica.TOTAL + 2 + TipoArma.TOTAL + 1);
        PERSONAJES_INSERTAR = sb.toString();

        // UPDATE Personajes: NIVEL, base, crecimiento, VALORACION WHERE NombreP
        sb.setLength(0);
        sb.append("UPDATE Personajes SET NIVEL = ?,");
        for (Estadistica e : Estadistica.VALORES) {
            sb.append(e.columnaBasePersonaje()).append(" = ?,");
        }
        for (Estadistica e : Estadistica.VALORES) {
            sb.append(e.columnaCrecimientoPersonaje()).append(" = ?,");
        }
        sb.append("VALORACION = ? WHERE NombreP = ?");
        PERSONAJES_ACTUALIZAR = sb.toString();
    }

    private static void marcadores(StringBuilder sb, int total) {
        for (int i = 0; i < total; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('?');
        }
        sb.append(')');
    }
}
