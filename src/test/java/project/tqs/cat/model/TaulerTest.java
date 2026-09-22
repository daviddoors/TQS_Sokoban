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
    }
}