package project.tqs.cat.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class PosicioTest {

	/**
     * Cas de prova: Creacio d'una posicio valida.
     * Tecnica: Caixa Negra - Particio Equivalent Valida (valors positius).
     * Resultat esperat: Els getters retornen els valors inicialitzats.
     */
    @Test
    void testCrearPosicioValida() {
        Posicio pos = new Posicio(2, 3);
        assertEquals(2, pos.getFila());
        assertEquals(3, pos.getColumna());
    }

}
