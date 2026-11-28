package project.tqs.cat.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import project.tqs.cat.model.mocks.AudioPlayerMock;
import project.tqs.cat.model.mocks.NivellLoaderMock;

/**
 * Tests de caixa blanca de JocSokoban (moureJugador i isNivellCompletat).
 * Es fan servir els mateixos mocks que a JocSokobanTest:
 * NivellLoaderMock i AudioPlayerMock (manuals) i ScoreRepository i
 * HistorialMoviments (Mockito).
 */
class JocSokobanCaixaBlancaTest {

    private NivellLoaderMock loader;
    private AudioPlayerMock audio;
    private ScoreRepository repo;
    private HistorialMoviments historial;
    private JocSokoban joc;

    @BeforeEach
    void setUp() {
        loader = new NivellLoaderMock();
        audio = new AudioPlayerMock();
        repo = mock(ScoreRepository.class);
        historial = mock(HistorialMoviments.class);
        joc = new JocSokoban(loader, audio, repo, historial);
    }

    /** Carrega un nivell 1 amb el tauler, el jugador i les caixes indicats i l'inicia. */
    private void carregar(Tauler tauler, Posicio jugador, Map<Posicio, Caixa> caixes) {
        loader.afegirNivellComplet(1, tauler, jugador, caixes);
        joc.iniciarNivell(1);
    }

    /**
     * Cas de prova: el jugador es a la cantonada (0,0) d'un tauler sense parets
     * i intenta sortir per dalt i per l'esquerra.
     * Tecnica: Caixa Blanca - path coverage, cami P2 (desti fora del tauler)
     * + Caixa Negra - valor limit (fila 0 i columna 0).
     * Resultat esperat: retorna false, el jugador no es mou i no es registra
     * cap moviment. Abans de la correccio, Posicio.moure llançava
     * IllegalArgumentException en calcular una coordenada negativa.
     */
    @Test
    void testMoureJugadorDesDeLaVoraNoSurtDelTauler() {
        Posicio cantonada = new Posicio(0, 0);
        carregar(new Tauler(3, 3), cantonada, new HashMap<>());

        assertFalse(joc.moureJugador(Direccio.AMUNT));
        assertEquals(cantonada, joc.getPosicioJugador());

        assertFalse(joc.moureJugador(Direccio.ESQUERRA));
        assertEquals(cantonada, joc.getPosicioJugador());

        verify(historial, never()).registrarMoviment(any());
    }

    /**
     * Cas de prova: el jugador empeny una caixa que es a la vora (fila 0 o
     * columna 0) cap a fora del tauler.
     * Tecnica: Caixa Blanca - path coverage, cami P5 (caixa i darrere fora del
     * tauler) + Caixa Negra - valor limit. Es el mateix error que l'anterior,
     * pero al segon calcul de posicio (desti de la caixa).
     * Resultat esperat: retorna false i ni el jugador ni la caixa es mouen.
     */
    @Test
    void testEmpenyerCaixaDesDeLaVoraNoSurtDelTauler() {
        Posicio posCaixa = new Posicio(0, 0);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(posCaixa, new Caixa(ColorSokoban.CAP));

        Posicio jugadorDreta = new Posicio(0, 1);
        carregar(new Tauler(3, 3), jugadorDreta, caixes);
        assertFalse(joc.moureJugador(Direccio.ESQUERRA));
        assertEquals(jugadorDreta, joc.getPosicioJugador());
        assertTrue(joc.getCaixes().containsKey(posCaixa));

        Posicio jugadorSota = new Posicio(1, 0);
        carregar(new Tauler(3, 3), jugadorSota, caixes);
        assertFalse(joc.moureJugador(Direccio.AMUNT));
        assertEquals(jugadorSota, joc.getPosicioJugador());
        assertTrue(joc.getCaixes().containsKey(posCaixa));

        verify(historial, never()).registrarMoviment(any());
    }

    // ---------------------------------------------------------------------
    // Path coverage de moureJugador
    //   P1 sense nivell iniciat                  -> IllegalStateException
    //   P2 desti fora del tauler                 -> false
    //   P3 desti no transitable (PARET/FORAT)    -> false
    //   P4 desti lliure sense caixa              -> es mou     (JocSokobanTest)
    //   P5 caixa i darrere fora del tauler       -> false
    //   P6 caixa i darrere un FORAT_BUIT         -> omple forat (JocSokobanTest)
    //   P7 caixa i darrere una PARET             -> false
    //   P8 caixa i darrere una altra caixa       -> false
    //   P9 caixa i darrere lliure                -> l'empeny  (JocSokobanTest)
    // ---------------------------------------------------------------------

    /**
     * Cas de prova: moure el jugador sense haver iniciat cap nivell.
     * Tecnica: Caixa Blanca - path coverage, cami P1 + Disseny per Contracte.
     * Resultat esperat: IllegalStateException i l'historial no es toca.
     */
    @Test
    void testMoureJugadorSenseNivellCamiP1() {
        assertThrows(IllegalStateException.class, () -> joc.moureJugador(Direccio.DRETA));

        verify(historial, never()).registrarMoviment(any());
    }

    /**
     * Cas de prova: el jugador es a la cantonada inferior dreta i intenta
     * sortir per baix i per la dreta (vora on la coordenada no es negativa).
     * Tecnica: Caixa Blanca - path coverage, cami P2 + Caixa Negra - valor limit.
     * La vora superior/esquerra del mateix cami es prova a
     * testMoureJugadorDesDeLaVoraNoSurtDelTauler.
     * Resultat esperat: retorna false i el jugador no es mou.
     */
    @Test
    void testMoureJugadorForaDelTaulerCamiP2() {
        Posicio cantonada = new Posicio(2, 2);
        carregar(new Tauler(3, 3), cantonada, new HashMap<>());

        assertFalse(joc.moureJugador(Direccio.AVALL));
        assertFalse(joc.moureJugador(Direccio.DRETA));

        assertEquals(cantonada, joc.getPosicioJugador());
        verify(historial, never()).registrarMoviment(any());
    }

    /**
     * Cas de prova: el desti del jugador es una paret o un forat buit.
     * Tecnica: Caixa Blanca - path coverage, cami P3 (una particio per
     * cada tipus no transitable).
     * Resultat esperat: retorna false i el jugador no es mou.
     */
    @Test
    void testMoureJugadorCasellaNoTransitableCamiP3() {
        Tauler tauler = new Tauler(3, 3);
        tauler.setCasella(new Posicio(1, 2), new Casella(TipusCasella.PARET));
        tauler.setCasella(new Posicio(1, 0), new Casella(TipusCasella.FORAT_BUIT));
        Posicio inici = new Posicio(1, 1);
        carregar(tauler, inici, new HashMap<>());

        assertFalse(joc.moureJugador(Direccio.DRETA));
        assertFalse(joc.moureJugador(Direccio.ESQUERRA));

        assertEquals(inici, joc.getPosicioJugador());
        verify(historial, never()).registrarMoviment(any());
    }

    /**
     * Cas de prova: el jugador empeny una caixa que te la vora dreta del
     * tauler just darrere.
     * Tecnica: Caixa Blanca - path coverage, cami P5 (la vora superior i
     * esquerra es prova a testEmpenyerCaixaDesDeLaVoraNoSurtDelTauler).
     * Resultat esperat: retorna false i ni el jugador ni la caixa es mouen.
     */
    @Test
    void testEmpenyerCaixaForaDelTaulerCamiP5() {
        Posicio posCaixa = new Posicio(1, 2);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(posCaixa, new Caixa(ColorSokoban.CAP));
        Posicio inici = new Posicio(1, 1);
        carregar(new Tauler(3, 3), inici, caixes);

        assertFalse(joc.moureJugador(Direccio.DRETA));

        assertEquals(inici, joc.getPosicioJugador());
        assertTrue(joc.getCaixes().containsKey(posCaixa));
        verify(historial, never()).registrarMoviment(any());
    }

    /**
     * Cas de prova: el jugador empeny una caixa que te una paret darrere.
     * Tecnica: Caixa Blanca - path coverage, cami P7.
     * Decisio/condicio de !casellaDestiCaixa.esTransitable() || caixes.containsKey(destiCaixa):
     * aquest cas es (C1 = T, C2 = -) -> decisio T.
     * Resultat esperat: retorna false i ni el jugador ni la caixa es mouen.
     */
    @Test
    void testEmpenyerCaixaContraParetCamiP7() {
        Tauler tauler = new Tauler(3, 5);
        tauler.setCasella(new Posicio(1, 3), new Casella(TipusCasella.PARET));
        Posicio posCaixa = new Posicio(1, 2);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(posCaixa, new Caixa(ColorSokoban.CAP));
        Posicio inici = new Posicio(1, 1);
        carregar(tauler, inici, caixes);

        assertFalse(joc.moureJugador(Direccio.DRETA));

        assertEquals(inici, joc.getPosicioJugador());
        assertTrue(joc.getCaixes().containsKey(posCaixa));
        verify(historial, never()).registrarMoviment(any());
    }

    /**
     * Cas de prova: el jugador empeny una caixa que te una altra caixa darrere.
     * Tecnica: Caixa Blanca - path coverage, cami P8.
     * Decisio/condicio (n. 2) de
     *   !casellaDestiCaixa.esTransitable() || caixes.containsKey(destiCaixa)
     * amb C1 = !esTransitable() i C2 = containsKey(destiCaixa):
     *   P7 (C1 = T, C2 = -) -> T   testEmpenyerCaixaContraParetCamiP7
     *   P8 (C1 = F, C2 = T) -> T   aquest test
     *   P9 (C1 = F, C2 = F) -> F   JocSokobanTest.testMoureJugadorEmpenyCaixaACasellaBuida
     * Cada condicio pren els valors T i F i la decisio tambe, de manera que
     * queda coberta la decisio/condicio (amb curtcircuit de ||, a P7 C2 no s'avalua).
     * Resultat esperat: retorna false i cap de les dues caixes es mou.
     */
    @Test
    void testEmpenyerCaixaContraCaixaCamiP8() {
        Posicio caixa1 = new Posicio(1, 2);
        Posicio caixa2 = new Posicio(1, 3);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(caixa1, new Caixa(ColorSokoban.CAP));
        caixes.put(caixa2, new Caixa(ColorSokoban.VERMELL));
        Posicio inici = new Posicio(1, 1);
        carregar(new Tauler(3, 5), inici, caixes);

        assertFalse(joc.moureJugador(Direccio.DRETA));

        assertEquals(inici, joc.getPosicioJugador());
        assertEquals(2, joc.getCaixes().size());
        assertEquals(ColorSokoban.CAP, joc.getCaixes().get(caixa1).getColor());
        assertEquals(ColorSokoban.VERMELL, joc.getCaixes().get(caixa2).getColor());
        verify(historial, never()).registrarMoviment(any());
    }
}
