package project.tqs.cat.model;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
    
    /**
     * Cas de prova: Creacio d'una posicio en els valors frontera i valors optics.
     * Tecnica: Caixa Negra - Valors Limit i Frontera (0, 1, valor mig 2, limit superior 4).
     */
    @Test
    void testCrearPosicioValorsFrontera() {
        // Limit inferior (0, 0)
        Posicio p0 = new Posicio(0, 0);
        assertEquals(0, p0.getFila());
        assertEquals(0, p0.getColumna());

        // Immediat interior (1, 1)
        Posicio p1 = new Posicio(1, 1);
        assertEquals(1, p1.getFila());
        assertEquals(1, p1.getColumna());

        // Valor mig (2, 2)
        Posicio pMig = new Posicio(2, 2);
        assertEquals(2, pMig.getFila());
        assertEquals(2, pMig.getColumna());

        // Limit superior d'un tauler 5x5 (4, 4)
        Posicio p4 = new Posicio(4, 4);
        assertEquals(4, p4.getFila());
        assertEquals(4, p4.getColumna());
    }

    /**
     * Cas de prova: Intent de creacio amb coordenades negatives violant el contracte.
     * Tecnica: Disseny per Contracte - Verificacio de Precondicio (requereix fila >= 0 && col >= 0).
     */
    @Test
    void testCrearPosicioNegativaInvalidaContracte() {
        // Limit immediat exterior inferior (-1)
        assertThrows(IllegalArgumentException.class, () -> new Posicio(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Posicio(0, -1));

        // Valors fortament negatius (-100)
        assertThrows(IllegalArgumentException.class, () -> new Posicio(-100, 2));
        assertThrows(IllegalArgumentException.class, () -> new Posicio(2, -100));
        assertThrows(IllegalArgumentException.class, () -> new Posicio(-100, -100));
    }
    
    /**
     * Cas de prova: Comprovació d'igualtat entre dues posicions.
     * Tècnica: Caixa Negra - Partició Equivalent (posicions coincidents i diferents).
     */
    @Test
    void testEqualsPosicio() {
        Posicio p1 = new Posicio(2, 3);
        Posicio p2 = new Posicio(2, 3);
        Posicio p3 = new Posicio(1, 3);
        Posicio p4 = new Posicio(2, 4);
        

        // Mateixes coordenades han de ser equivalents
        assertEquals(p1, p2);

        // Coordenades diferents han de ser diferents
        assertNotEquals(p1, p3);
        assertNotEquals(p1, p4);

        // Comparació amb null o un altre tipus d'objecte
        assertNotEquals(p1, null);
        assertNotEquals(p1, "un_text");
    }
    
    /**
     * Cas de prova: Moure una posicio en les quatre direccions.
     * Tecnica: Data-driven testing (@CsvSource) + Caixa Negra - Particions Equivalents
     * (una per direccio) i valors limit (moure's des de la fila/columna 0 cap a dins).
     * Columnes: fila inicial, columna inicial, direccio, fila esperada, columna esperada
     */
    @ParameterizedTest
    @CsvSource({
        "2, 2, AMUNT,    1, 2",
        "2, 2, AVALL,    3, 2",
        "2, 2, ESQUERRA, 2, 1",
        "2, 2, DRETA,    2, 3",
        "0, 0, AVALL,    1, 0",
        "0, 0, DRETA,    0, 1",
        "1, 1, AMUNT,    0, 1",
        "1, 1, ESQUERRA, 1, 0"
    })
    void testMoureDataDriven(int fila, int columna, Direccio dir, int filaEsperada, int columnaEsperada) {
        Posicio origen = new Posicio(fila, columna);

        assertEquals(new Posicio(filaEsperada, columnaEsperada), origen.moure(dir));
        // Posicio es immutable: l'origen no canvia
        assertEquals(new Posicio(fila, columna), origen);
    }

    /**
     * Cas de prova: Moure's fora del tauler per les vores superior i esquerra.
     * Tecnica: Disseny per Contracte (la posicio resultant no pot ser negativa) +
     * Caixa Negra - valors limit exteriors.
     */
    @Test
    void testMoureForaVoraContracte() {
        assertThrows(IllegalArgumentException.class, () -> new Posicio(0, 3).moure(Direccio.AMUNT));
        assertThrows(IllegalArgumentException.class, () -> new Posicio(3, 0).moure(Direccio.ESQUERRA));
    }
    
    /**
     * Cas de prova: Dues posicions iguals han de tenir el mateix hashCode.
     * Tecnica: Caixa Negra - Particio Equivalent (objectes iguals segons equals).
     * Motiu: contracte de Java (equals => mateix hashCode). Posicio s'utilitza com a
     * clau del Map de caixes de JocSokoban.
     */
    @Test
    
    void testHashCodeCoherentAmbEquals() {
        assertEquals(new Posicio(2, 3).hashCode(), new Posicio(2, 3).hashCode());
        assertEquals(new Posicio(0, 0).hashCode(), new Posicio(0, 0).hashCode());
    }
    
    /**
     * Cas de prova: Posicions simetriques han de tenir hashCode diferent i
     * Posicio ha de funcionar com a clau d'un HashMap.
     * Tecnica: Caixa Negra - Particio Equivalent (posicions diferents).
     * Amb una versio 1 "fila + columna" aquest test falla: (1,2) i (2,1) donen 3.
     */
    @Test
    void testHashCodePosicionsSimetriques() {
        assertNotEquals(new Posicio(1, 2).hashCode(), new Posicio(2, 1).hashCode());
        assertNotEquals(new Posicio(0, 3).hashCode(), new Posicio(3, 0).hashCode());

        Map<Posicio, String> caixes = new HashMap<>();
        caixes.put(new Posicio(1, 2), "caixa A");
        caixes.put(new Posicio(2, 1), "caixa B");
        assertEquals(2, caixes.size());
        assertEquals("caixa A", caixes.get(new Posicio(1, 2)));
        assertEquals("caixa B", caixes.get(new Posicio(2, 1)));
    }

}
