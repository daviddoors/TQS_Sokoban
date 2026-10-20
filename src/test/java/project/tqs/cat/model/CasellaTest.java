package project.tqs.cat.model;

import static org.junit.jupiter.api.Assertions.*;
import static project.tqs.cat.model.ColorSokoban.*;
import static project.tqs.cat.model.TipusCasella.*;

import org.junit.jupiter.api.Test;

class CasellaTest {

    // Caixa negra - particio "transitable"
    @Test
    void testEsTransitable() {
        assertTrue(new Casella(TERRA).esTransitable());
        assertTrue(new Casella(DESTI).esTransitable());
        assertTrue(new Casella(FORAT_OMPLERT).esTransitable());
    }

    // Caixa negra - particio "no transitable"
    @Test
    void testNoEsTransitable() {
        assertFalse(new Casella(PARET).esTransitable());
        assertFalse(new Casella(FORAT_BUIT).esTransitable());
    }


}