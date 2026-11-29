package project.tqs.cat.model;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import org.junit.jupiter.api.Test;

public class TaulerTest {

    /**
     * Cas de prova: Comprovar la creació correcta d'un tauler buit amb dimensions vàlides.
     * Tècnica: Caixa Negra - Partició Equivalent Vàlida (dimensions positives: 5 files, 5 columnes).
     * Resultat esperat: El tauler s'instancia correctament i conserva les dimensions indicades.
     */
    @Test
    void testCrearTaulerDimensionsValides() {
        // En TDD comencem pel test que falla abans d'implementar la classe (Fase Vermella)
        Tauler tauler = new Tauler(5, 5);

        assertNotNull(tauler);
        assertEquals(5, tauler.getFiles());
        assertEquals(5, tauler.getColumnes());
        
     // Limit inferior valid (1x1)
        Tauler taulerMinim = new Tauler(1, 1);
        assertEquals(1, taulerMinim.getFiles());
        assertEquals(1, taulerMinim.getColumnes());

        // Valor mig tipic
        Tauler taulerMig = new Tauler(10, 10);
        assertEquals(10, taulerMig.getFiles());
        assertEquals(10, taulerMig.getColumnes());
    }
    
    /**
     * Cas de prova: Comprovar si una coordenada esta dins dels limits d'un tauler 5x5.
     * Tecnica: Data-driven testing (dades al fitxer tauler_posicions_5x5.csv) +
     * Caixa Negra - Valors Limit (0, 4), immediats interiors (1, 3), valor mig (2)
     * i Particions No Valides (-1, -100, 5, 100 per cada eix).
     * Columnes del CSV: fila, columna, resultat esperat, descripcio del cas
     */
    @ParameterizedTest
    @CsvFileSource(resources = "/tauler_posicions_5x5.csv", numLinesToSkip = 1)
    void testPosicioDinsLimits(int fila, int columna, boolean esperat, String cas) {
        Tauler tauler = new Tauler(5, 5);
        assertEquals(esperat, tauler.esPosicioValida(fila, columna), cas);
    }
    
    /**
     * Cas de prova: Creacio d'un tauler amb dimensions no valides (<= 0).
     * Tecnica: Disseny per Contracte (precondicio files > 0 && columnes > 0) +
     * Caixa Negra - valor frontera (0), immediat exterior (-1) i extrem (-100).
     */
    
    @Test
    void testCrearTaulerDimensionsNoValidesContracte() {
        // Valors frontera no valids (0)
        assertThrows(IllegalArgumentException.class, () -> new Tauler(0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Tauler(5, 0));

        // Valors immediats negatius (-1)
        assertThrows(IllegalArgumentException.class, () -> new Tauler(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> new Tauler(5, -1));

        // Valors molt negatius (-100)
        assertThrows(IllegalArgumentException.class, () -> new Tauler(-100, 5));
        assertThrows(IllegalArgumentException.class, () -> new Tauler(5, -100));
        assertThrows(IllegalArgumentException.class, () -> new Tauler(-100, -100));
    }
    

    /**
     * Cas de prova: Cobertura de decisio i condicio d'esPosicioValida.
     * Tecnica: Caixa Blanca. La decisio te 4 condicions:
     *   c1: fila >= 0   c2: fila < files   c3: columna >= 0   c4: columna < columnes
     * Cada condicio pren el valor cert i fals, i la decisio tambe.
     * Tauler 3x4 (no quadrat, per detectar si s'intercanvien files i columnes).
     */
    @Test
    void testEsPosicioValidaDecisioCondicio() {
        Tauler tauler = new Tauler(3, 4);
        assertTrue(tauler.esPosicioValida(1, 1));    // c1=T c2=T c3=T c4=T -> T
        assertFalse(tauler.esPosicioValida(-1, 1));  // c1=F                -> F
        assertFalse(tauler.esPosicioValida(3, 1));   // c1=T c2=F           -> F
        assertFalse(tauler.esPosicioValida(1, -1));  // c1=T c2=T c3=F      -> F
        assertFalse(tauler.esPosicioValida(1, 4));   // c1=T c2=T c3=T c4=F -> F
        assertTrue(tauler.esPosicioValida(2, 3));    // limits superiors valids
    }
    
    /**
     * Cas de prova: Un tauler nou te totes les caselles de TERRA.
     * Tecnica: Loop testing de bucles aniuats (files x columnes). Es prova el bucle
     * intern i l'extern amb 1 iteracio, 2 iteracions i un valor tipic.
     */
    @Test
    void testGraellaInicialTerra() {
        int[][] mides = { {1, 1}, {1, 2}, {2, 1}, {2, 2}, {1, 7}, {7, 1}, {5, 8} };
        for (int[] m : mides) {
            Tauler tauler = new Tauler(m[0], m[1]);
            for (int f = 0; f < m[0]; f++) {
                for (int c = 0; c < m[1]; c++) {
                    Casella casella = tauler.getCasella(new Posicio(f, c));
                    assertNotNull(casella, "Casella null a " + f + "," + c);
                    assertEquals(TipusCasella.TERRA, casella.getTipus());
                }
            }
        }
    }

    /**
     * Cas de prova: Canviar una casella no afecta les altres.
     * Tecnica: Caixa Negra - particio valida + valors limit (cantonades del tauler).
     */
    @Test
    void testSetGetCasella() {
        Tauler tauler = new Tauler(3, 4);
        Casella paret = new Casella(TipusCasella.PARET);
        Casella desti = new Casella(TipusCasella.DESTI, ColorSokoban.BLAU);

        tauler.setCasella(new Posicio(0, 0), paret);
        tauler.setCasella(new Posicio(2, 3), desti);

        assertSame(paret, tauler.getCasella(new Posicio(0, 0)));
        assertSame(desti, tauler.getCasella(new Posicio(2, 3)));
        assertEquals(TipusCasella.TERRA, tauler.getCasella(new Posicio(0, 1)).getTipus());
        assertEquals(TipusCasella.TERRA, tauler.getCasella(new Posicio(1, 0)).getTipus());
        assertNotSame(tauler.getCasella(new Posicio(1, 1)), tauler.getCasella(new Posicio(1, 2)));
    }
    

    /**
     * Cas de prova: Precondicions de getCasella i setCasella.
     * Tecnica: Disseny per Contracte - posicio != null i dins del tauler, casella != null.
     * Valors limit exteriors en un tauler 3x4: fila 3, columna 4.
     */
    @Test
    void testCasellaContracte() {
        Tauler tauler = new Tauler(3, 4);
        Casella terra = new Casella(TipusCasella.TERRA);

        assertThrows(IllegalArgumentException.class, () -> tauler.getCasella(null));
        assertThrows(IllegalArgumentException.class, () -> tauler.getCasella(new Posicio(3, 0)));
        assertThrows(IllegalArgumentException.class, () -> tauler.getCasella(new Posicio(0, 4)));

        assertThrows(IllegalArgumentException.class, () -> tauler.setCasella(null, terra));
        assertThrows(IllegalArgumentException.class, () -> tauler.setCasella(new Posicio(3, 0), terra));
        assertThrows(IllegalArgumentException.class, () -> tauler.setCasella(new Posicio(0, 4), terra));
        assertThrows(IllegalArgumentException.class, () -> tauler.setCasella(new Posicio(0, 0), null));
    }
}