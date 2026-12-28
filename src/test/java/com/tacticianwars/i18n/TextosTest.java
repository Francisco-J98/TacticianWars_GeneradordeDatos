package com.tacticianwars.i18n;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.io.InputStreamReader;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TextosTest {

    private static Properties cargar(String fichero) throws IOException {
        final Properties p = new Properties();
        try (InputStream in = TextosTest.class.getResourceAsStream("/i18n/" + fichero)) {
            assertNotNull(in, fichero);
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        return p;
    }

    @Test
    void todosLosIdiomasDefinenExactamenteLasMismasClaves() throws IOException {
        final Set<String> esperadas = new TreeSet<>();
        for (Texto t : Texto.values()) {
            esperadas.add(t.name());
        }
        for (String fichero : new String[] {"textos.properties", "textos_en.properties", "textos_fr.properties"}) {
            assertEquals(esperadas, new TreeSet<>(cargar(fichero).stringPropertyNames()), fichero);
        }
    }

    @Test
    void cadaIdiomaResuelveSusPropiosTextos() {
        assertEquals("Clases", new Textos(Idioma.ESPANOL).get(Texto.TAB_CLASES));
        assertEquals("Classes", new Textos(Idioma.INGLES).get(Texto.TAB_CLASES));
        assertEquals("Personnages", new Textos(Idioma.FRANCES).get(Texto.TAB_PERSONAJES));
        assertEquals("Épée", new Textos(Idioma.FRANCES).get(Texto.ARMA_ESPADA));
        assertNotEquals(new Textos(Idioma.ESPANOL).get(Texto.ATA), new Textos(Idioma.INGLES).get(Texto.ATA));
    }

    @Test
    void formatoInsertaParametros() {
        final Textos es = new Textos(Idioma.ESPANOL);
        assertEquals("Escriba: 'Soy un Ser Humano' para acceder a la aplicación.",
                es.formato(Texto.PEDIR_FRASE, es.get(Texto.FRASE_HUMANO)));
    }

    @Test
    void codigosDeIdiomaCompatiblesConParametrosConf() {
        assertEquals(Idioma.ESPANOL, Idioma.desdeCodigo("0"));
        assertEquals(Idioma.INGLES, Idioma.desdeCodigo("1"));
        assertEquals(Idioma.FRANCES, Idioma.desdeCodigo("2"));
        assertEquals(Idioma.ESPANOL, Idioma.desdeCodigo(null));
    }
}
