package project.tqs.cat.model;

// Tests fets amb l'ajuda de Claude (IA, Anthropic).

import static org.junit.jupiter.api.Assertions.*;
import static project.tqs.cat.model.ColorSokoban.*;

import org.junit.jupiter.api.Test;

class CaixaTest {

    // ===================== Commit 1 (fase vermella) =====================

    /**
     * Cas de prova: Una caixa nova te el color indicat i no esta enfonsada.
     * Tecnica: Caixa Negra - Particions Equivalents (una per color).
     */
    @Test
    void testCaixaNova() {
        assertEquals(VERMELL, new Caixa(VERMELL).getColor());
        assertEquals(BLAU, new Caixa(BLAU).getColor());
        assertEquals(VERD, new Caixa(VERD).getColor());
        assertEquals(CAP, new Caixa(CAP).getColor());
        assertFalse(new Caixa(CAP).isEnfonsada());
    }
    
 // ===================== Commit 3 (fase vermella) =====================

    /**
     * Cas de prova: Enfonsar una caixa (cau en un forat).
     * Tecnica: Caixa Negra - Particio Equivalent Valida (caixa no enfonsada).
     */
    @Test
    void testEnfonsar() {
        Caixa caixa = new Caixa(VERD);
        caixa.enfonsar();
        assertTrue(caixa.isEnfonsada());
        assertEquals(VERD, caixa.getColor());
    }
    
 // ===================== Commit 5 (fase vermella) =====================

    /**
     * Cas de prova: Precondicions de Caixa.
     * Tecnica: Disseny per Contracte:
     *  - constructor: color != null (IllegalArgumentException)
     *  - enfonsar: la caixa no pot estar ja enfonsada (IllegalStateException)
     */
    @Test
    void testCaixaContracte() {
        assertThrows(IllegalArgumentException.class, () -> new Caixa(null));

        Caixa caixa = new Caixa(BLAU);
        caixa.enfonsar();
        assertThrows(IllegalStateException.class, () -> caixa.enfonsar());
        assertTrue(caixa.isEnfonsada());
    }
}