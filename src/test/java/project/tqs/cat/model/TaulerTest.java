package project.tqs.cat.model;
import static org.junit.jupiter.api.Assertions.*;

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
     * Cas de prova: Comprovar si una coordenada està dins dels límits del tauler.
     * Tècnica: Caixa Negra - Valors Límit (0, files-1, columnes-1) i Valors No Vàlids (-1, >=files).
     */
    @Test
    void testPosicioDinsLimits() {
        Tauler tauler = new Tauler(5, 5);

     // Valors valids: limits (0 i 4), immediats interiors (1 i 3) i valor mig (2)
        assertTrue(tauler.esPosicioValida(0, 0));
        assertTrue(tauler.esPosicioValida(1, 1));
        assertTrue(tauler.esPosicioValida(2, 2));
        assertTrue(tauler.esPosicioValida(3, 3));
        assertTrue(tauler.esPosicioValida(4, 4));

        // Limits inferiors i valors negatius (a - 1 i molt per sota)
        assertFalse(tauler.esPosicioValida(-1, 2));
        assertFalse(tauler.esPosicioValida(-100, 2));
        assertFalse(tauler.esPosicioValida(2, -1));
        assertFalse(tauler.esPosicioValida(2, -100));

        // Limits superiors i valors superiors (b + 1 i molt per sobre)
        assertFalse(tauler.esPosicioValida(5, 2));
        assertFalse(tauler.esPosicioValida(100, 2));
        assertFalse(tauler.esPosicioValida(2, 5));
        assertFalse(tauler.esPosicioValida(2, 100));

        // Ambdos eixos fora de limits simultaniament
        assertFalse(tauler.esPosicioValida(-1, -1));
        assertFalse(tauler.esPosicioValida(5, 5));
        assertFalse(tauler.esPosicioValida(-100, 100));
    }
    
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
}