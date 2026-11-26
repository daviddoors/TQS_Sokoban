package project.tqs.cat.model;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NivellLoaderFitxerTest {

    private NivellLoaderFitxer loader;

    @BeforeEach
    void setUp() {
        loader = new NivellLoaderFitxer("src/test/resources/nivells");
    }

    private TipusCasella tipus(Tauler t, int f, int c) {
        return t.getCasella(new Posicio(f, c)).getTipus();
    }

    /**
     * Cas de prova: Carregar un nivell tipic de 5x7 (nivell1.txt).
     * Tecnica: Loop testing de bucles aniuats (valor tipic) + Caixa Negra
     * (una particio per cada simbol del format).
     */
    @Test
    void testCarregarNivellTipic() {
        Tauler t = loader.carregarNivell(1);

        assertEquals(5, t.getFiles());
        assertEquals(7, t.getColumnes());
        assertEquals(TipusCasella.PARET, tipus(t, 0, 0));
        assertEquals(TipusCasella.PARET, tipus(t, 4, 6));
        assertEquals(TipusCasella.TERRA, tipus(t, 1, 2));
        assertEquals(TipusCasella.DESTI, tipus(t, 1, 5));
        assertEquals(ColorSokoban.CAP, t.getCasella(new Posicio(1, 5)).getColorDesti());
        assertEquals(ColorSokoban.VERMELL, t.getCasella(new Posicio(2, 2)).getColorDesti());
        assertEquals(ColorSokoban.BLAU, t.getCasella(new Posicio(3, 5)).getColorDesti());
        assertEquals(TipusCasella.FORAT_BUIT, tipus(t, 3, 2));
        assertEquals(TipusCasella.TERRA, tipus(t, 1, 1));
        assertEquals(TipusCasella.TERRA, tipus(t, 1, 3));
    }
    
    /**
     * Cas de prova: Posicio del jugador i caixes del nivell tipic.
     * Tecnica: Caixa Negra - particions dels simbols @, $, R.
     */
    @Test
    void testJugadorICaixes() {
        loader.carregarNivell(1);

        assertEquals(new Posicio(1, 1), loader.getPosicioJugador(1));
        Map<Posicio, Caixa> caixes = loader.getCaixes(1);
        assertEquals(3, caixes.size());
        assertEquals(ColorSokoban.CAP, caixes.get(new Posicio(1, 3)).getColor());
        assertEquals(ColorSokoban.VERMELL, caixes.get(new Posicio(2, 4)).getColor());
        assertEquals(ColorSokoban.CAP, caixes.get(new Posicio(3, 4)).getColor());
    }
}