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


    // Caixa negra - el constructor guarda el tipus indicat
    @Test
    void testGetTipus() {
        assertEquals(TERRA, new Casella(TERRA).getTipus());
        assertEquals(PARET, new Casella(PARET).getTipus());
        assertEquals(DESTI, new Casella(DESTI).getTipus());
    }

        // Caixa negra - sense indicar color, el color es CAP
    @Test
    void testColorPerDefecte() {
        assertEquals(CAP, new Casella(TERRA).getColorDesti());
        assertEquals(CAP, new Casella(DESTI).getColorDesti());
    }

    // Caixa negra - un desti accepta tots els colors (una particio per color)
    @Test
    void testDestiAmbColor() {
        assertEquals(VERMELL, new Casella(DESTI, VERMELL).getColorDesti());
        assertEquals(BLAU, new Casella(DESTI, BLAU).getColorDesti());
        assertEquals(VERD, new Casella(DESTI, VERD).getColorDesti());
        assertEquals(CAP, new Casella(DESTI, CAP).getColorDesti());
    }

    // Disseny per contracte - precondicions dels constructors
    @Test
    void testConstructorIncorrecte() {
        // tipus o color null
        assertThrows(IllegalArgumentException.class, () -> new Casella(null));
        assertThrows(IllegalArgumentException.class, () -> new Casella(DESTI, null));
        // color en una casella que no es desti
        assertThrows(IllegalArgumentException.class, () -> new Casella(TERRA, BLAU));
        assertThrows(IllegalArgumentException.class, () -> new Casella(PARET, VERD));
        // una casella que no es desti amb color CAP si que es correcta
        assertEquals(CAP, new Casella(TERRA, CAP).getColorDesti());
    }

    // Caixa negra - omplir un forat buit (particio valida)
    @Test
    void testOmplirForat() {
        Casella forat = new Casella(FORAT_BUIT);
        forat.omplirForat();
        assertEquals(FORAT_OMPLERT, forat.getTipus());
        assertTrue(forat.esTransitable());
    }

    // Disseny per contracte - nomes es pot omplir un FORAT_BUIT (particions no valides)
    @Test
    void testOmplirForatIncorrecte() {
        assertThrows(IllegalStateException.class, () -> new Casella(TERRA).omplirForat());
        assertThrows(IllegalStateException.class, () -> new Casella(PARET).omplirForat());
        assertThrows(IllegalStateException.class, () -> new Casella(FORAT_OMPLERT).omplirForat());
        assertThrows(IllegalStateException.class, () -> new Casella(DESTI).omplirForat());
    }
    
    /**
     * Cas de prova: Combinacio de parametres (TipusCasella x ColorSokoban) al constructor.
     * Tecnica: Caixa Negra - Pairwise testing (redueix les 5x4=20 combinacions a un conjunt
     * minim representatiu que cobreix cada tipus de casella i cada color valid/invalid).
     */
    @Test
    void testConstructorPairwiseTipusIColor() {
        // Combinacions valides (DESTI amb qualsevol color, o qualsevol tipus amb CAP)
        assertEquals(VERMELL, new Casella(DESTI, VERMELL).getColorDesti());
        assertEquals(BLAU, new Casella(DESTI, BLAU).getColorDesti());
        assertEquals(VERD, new Casella(DESTI, VERD).getColorDesti());
        assertEquals(CAP, new Casella(DESTI, CAP).getColorDesti());
        assertEquals(CAP, new Casella(TERRA, CAP).getColorDesti());
        assertEquals(CAP, new Casella(PARET, CAP).getColorDesti());
        assertEquals(CAP, new Casella(FORAT_BUIT, CAP).getColorDesti());
        assertEquals(CAP, new Casella(FORAT_OMPLERT, CAP).getColorDesti());

        // Combinacions invalides (casella no DESTI amb color != CAP)
        assertThrows(IllegalArgumentException.class, () -> new Casella(TERRA, VERMELL));
        assertThrows(IllegalArgumentException.class, () -> new Casella(PARET, BLAU));
        assertThrows(IllegalArgumentException.class, () -> new Casella(FORAT_BUIT, VERD));
        assertThrows(IllegalArgumentException.class, () -> new Casella(FORAT_OMPLERT, VERMELL));
    }

}