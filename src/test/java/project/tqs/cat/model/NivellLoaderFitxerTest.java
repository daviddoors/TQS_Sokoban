package project.tqs.cat.model;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import project.tqs.cat.model.mocks.AudioPlayerMock;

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
    
    /**
     * Cas de prova: Loop testing dels bucles aniuats.
     *  - nivell2.txt  "@"                1 fila x 1 columna  (1 iteracio a cada bucle)
     *  - nivell3.txt  "@$."              1 fila x 3 columnes (bucle extern 1, intern n)
     *  - nivell4.txt  "@" "$" "."        3 files x 1 columna (bucle extern n, intern 1)
     *  - nivell5.txt  "@$" ".$G"         2 files x 3 columnes (2 iteracions, files de mida diferent)
     */
    @Test
    void testBuclesAniuats() {
        Tauler t2 = loader.carregarNivell(2);
        assertEquals(1, t2.getFiles());
        assertEquals(1, t2.getColumnes());
        assertEquals(new Posicio(0, 0), loader.getPosicioJugador(2));
        assertTrue(loader.getCaixes(2).isEmpty());

        Tauler t3 = loader.carregarNivell(3);
        assertEquals(1, t3.getFiles());
        assertEquals(3, t3.getColumnes());
        assertEquals(TipusCasella.DESTI, tipus(t3, 0, 2));
        assertEquals(1, loader.getCaixes(3).size());

        Tauler t4 = loader.carregarNivell(4);
        assertEquals(3, t4.getFiles());
        assertEquals(1, t4.getColumnes());
        assertEquals(TipusCasella.DESTI, tipus(t4, 2, 0));
        assertNotNull(loader.getCaixes(4).get(new Posicio(1, 0)));

        Tauler t5 = loader.carregarNivell(5);
        assertEquals(2, t5.getFiles());
        assertEquals(3, t5.getColumnes());
        assertEquals(TipusCasella.PARET, tipus(t5, 0, 2));   // fila curta completada amb PARET
        assertEquals(TipusCasella.DESTI, tipus(t5, 1, 0));
        assertEquals(3, loader.getCaixes(5).size());
        assertEquals(ColorSokoban.VERD, loader.getCaixes(5).get(new Posicio(1, 2)).getColor());
    }

    /**
     * Cas de prova: Files de longitud diferent (nivell6.txt):
     *   #####
     *   #@-#
     *   ####
     * Tecnica: Caixa Negra - valor limit (fila mes curta que la mes llarga).
     */
    @Test
    void testFilesDeMidaDiferent() {
        Tauler t = loader.carregarNivell(6);
        assertEquals(3, t.getFiles());
        assertEquals(5, t.getColumnes());
        assertEquals(TipusCasella.PARET, tipus(t, 1, 4));
        assertEquals(TipusCasella.PARET, tipus(t, 2, 4));
    }
    

    /**
     * Cas de prova: Errors de lectura i precondicions de NivellLoaderFitxer.
     * Tecnica: Disseny per Contracte + Caixa Negra (particions no valides):
     *  - constructor amb directori nul o buit -> IllegalArgumentException
     *  - idNivell <= 0 -> IllegalArgumentException
     *  - fitxer inexistent -> retorna null (segons el contracte de NivellLoader)
     *  - fitxer buit (nivell7.txt) -> IllegalStateException
     *  - fitxer sense jugador '@' (nivell8.txt) -> IllegalStateException
     */
    @Test
    void testContracte() {
        assertThrows(IllegalArgumentException.class, () -> new NivellLoaderFitxer(null));
        assertThrows(IllegalArgumentException.class, () -> new NivellLoaderFitxer(""));
        assertThrows(IllegalArgumentException.class, () -> new NivellLoaderFitxer("   "));
        assertThrows(IllegalArgumentException.class, () -> loader.carregarNivell(0));
        assertThrows(IllegalArgumentException.class, () -> loader.carregarNivell(-3));

        assertNull(loader.carregarNivell(999));

        assertThrows(IllegalStateException.class, () -> loader.carregarNivell(7));
        assertThrows(IllegalStateException.class, () -> loader.carregarNivell(8));
    }
    

    /**
     * Cas de prova: Integracio real entre NivellLoaderFitxer i JocSokoban.
     * Tecnica: Prova d'integracio (substituint el mock del loader per la implementacio real).
     */
    @Test
    void testIntegracioAmbJocSokoban() {
        AudioPlayerMock audioMock = new AudioPlayerMock();
        ScoreRepository repoMock = mock(ScoreRepository.class);
        HistorialMoviments historialMock = mock(HistorialMoviments.class);

        JocSokoban joc = new JocSokoban(loader, audioMock, repoMock, historialMock);
        joc.iniciarNivell(1);

        assertEquals(1, joc.getNivellActual());
        assertNotNull(joc.getTauler());
        assertEquals(5, joc.getTauler().getFiles());
        assertEquals(7, joc.getTauler().getColumnes());
        assertEquals(TipusCasella.DESTI, joc.getTauler().getCasella(new Posicio(1, 5)).getTipus());
    }
    
    /**
     * Cas de prova: Loop testing del bucle simple que calcula la linia mes llarga
     * (for (int i = 0; i < files; i++) { if (llargada > columnes) ... }).
     * Tecnica: Caixa Blanca - loop testing de bucle simple.
     *  - 0 iteracions: no es pot donar. Un fitxer sense linies (nivell7.txt)
     *    llança IllegalStateException a l'if (linies.isEmpty()) abans del bucle.
     *  - 1 iteracio:  nivell2.txt  "@"                      -> 1 columna
     *  - 2 iteracions: nivell5.txt "@" / ".$G"              -> 3 (la mes llarga es l'ultima)
     *  - m = 3:       nivell6.txt  5 / 4 / 4 caracters       -> 5 (la mes llarga es la primera)
     *  - n = 5:       nivell1.txt  totes de 7 caracters      -> 7 (empats: l'if nomes es cert la 1a vegada)
     *  - n = 5:       nivell9.txt  3 / 3 / 7 / 3 / 3          -> 7 (la mes llarga es la del mig)
     * Les files mes curtes que la mes llarga es completen amb PARET.
     * El bucle no te un maxim d'iteracions, de manera que no hi ha casos n-1, n, n+1.
     */
    @Test
    void testLoopSimpleLiniaMesLlarga() {
        assertEquals(1, loader.carregarNivell(2).getColumnes());
        assertEquals(3, loader.carregarNivell(5).getColumnes());
        assertEquals(5, loader.carregarNivell(6).getColumnes());
        assertEquals(7, loader.carregarNivell(1).getColumnes());

        Tauler t9 = loader.carregarNivell(9);
        assertEquals(5, t9.getFiles());
        assertEquals(7, t9.getColumnes());
        assertEquals(TipusCasella.TERRA, tipus(t9, 2, 5));
        assertEquals(TipusCasella.PARET, tipus(t9, 0, 6));
        assertEquals(TipusCasella.PARET, tipus(t9, 4, 6));
        assertEquals(new Posicio(1, 1), loader.getPosicioJugador(9));
    }

    /**
     * Cas de prova: el bucle fa 1 iteracio pero la linia es buida (nivell10.txt
     * conte nomes un salt de linia), de manera que l'if del bucle mai es cert i
     * columnes es queda a 0.
     * Tecnica: Caixa Blanca - loop testing de bucle simple (1 iteracio sense
     * entrar a l'if) + Disseny per Contracte.
     * Resultat esperat: IllegalStateException ("no te columnes").
     */
    @Test
    void testLoopSimpleLiniaBuidaSenseColumnes() {
        assertThrows(IllegalStateException.class, () -> loader.carregarNivell(10));
    }

    /**
     * Cas de prova: Carrega de tots els 8 nivells jugables del projecte.
     * Tecnica: Prova d'integracio i Caixa Negra - Particio Equivalent Valida
     * (comprova que cada nivell de produccio existeix, te jugador i te caixes).
     */
    @Test
    void testCarregarTotsElsVuitNivellsValids() {
        NivellLoaderFitxer loader = new NivellLoaderFitxer("src/main/resources/nivells");
        for (int id = 1; id <= 8; id++) {
            Tauler tauler = loader.carregarNivell(id);
            assertNotNull(tauler, "El nivell " + id + " hauria d'existir");
            assertNotNull(loader.getPosicioJugador(id), "El nivell " + id + " ha de tenir jugador");
            assertFalse(loader.getCaixes(id).isEmpty(), "El nivell " + id + " ha de tenir caixes");
        }
    }
}