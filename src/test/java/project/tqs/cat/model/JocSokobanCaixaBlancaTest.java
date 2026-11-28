package project.tqs.cat.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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

    // ---------------------------------------------------------------------
    // Path coverage d'isNivellCompletat
    //   Q1 sense nivell                                   -> IllegalStateException
    //   Q2 0 caixes                                       -> false
    //   Q3 una caixa fora de desti                        -> false
    //   Q4 caixa i desti de color diferent (cap es CAP)   -> false
    //   Q5 totes a desti i colors compatibles             -> true
    // ---------------------------------------------------------------------

    /** Identificador del proxim nivell creat amb nivellAmbCaixaSobreDesti. */
    private int seguentNivell = 1;

    /**
     * Inicia un nivell nou d'1x3 amb una caixa del color indicat situada
     * directament sobre un desti del color indicat.
     */
    private void nivellAmbCaixaSobreDesti(ColorSokoban colorCaixa, ColorSokoban colorDesti) {
        Tauler tauler = new Tauler(1, 3);
        Posicio posDesti = new Posicio(0, 2);
        tauler.setCasella(posDesti, new Casella(TipusCasella.DESTI, colorDesti));
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(posDesti, new Caixa(colorCaixa));
        loader.afegirNivellComplet(seguentNivell, tauler, new Posicio(0, 0), caixes);
        joc.iniciarNivell(seguentNivell);
        seguentNivell++;
    }

    /**
     * Cas de prova: consultar si el nivell esta completat sense nivell iniciat.
     * Tecnica: Caixa Blanca - path coverage, cami Q1 + Disseny per Contracte.
     * Resultat esperat: IllegalStateException.
     */
    @Test
    void testIsNivellCompletatSenseNivellCamiQ1() {
        assertThrows(IllegalStateException.class, () -> joc.isNivellCompletat());
    }

    /**
     * Cas de prova: nivell sense cap caixa (encara que hi hagi destins).
     * Tecnica: Caixa Blanca - path coverage, cami Q2 + Caixa Negra - valor limit (0 caixes).
     * Resultat esperat: false (un nivell sense caixes no es pot completar).
     */
    @Test
    void testIsNivellCompletatSenseCaixesCamiQ2() {
        Tauler tauler = new Tauler(1, 3);
        tauler.setCasella(new Posicio(0, 2), new Casella(TipusCasella.DESTI));
        carregar(tauler, new Posicio(0, 0), new HashMap<>());

        assertFalse(joc.isNivellCompletat());
    }

    /**
     * Cas de prova: l'unica caixa del nivell es sobre TERRA, no sobre un desti.
     * Tecnica: Caixa Blanca - path coverage, cami Q3.
     * Resultat esperat: false.
     */
    @Test
    void testIsNivellCompletatCaixaForaDeDestiCamiQ3() {
        Tauler tauler = new Tauler(1, 3);
        tauler.setCasella(new Posicio(0, 2), new Casella(TipusCasella.DESTI));
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(new Posicio(0, 1), new Caixa(ColorSokoban.CAP));
        carregar(tauler, new Posicio(0, 0), caixes);

        assertFalse(joc.isNivellCompletat());
    }

    /**
     * Cas de prova: caixa VERMELL sobre un desti BLAU.
     * Tecnica: Caixa Blanca - path coverage, cami Q4.
     * Resultat esperat: false.
     */
    @Test
    void testIsNivellCompletatColorsDiferentsCamiQ4() {
        nivellAmbCaixaSobreDesti(ColorSokoban.VERMELL, ColorSokoban.BLAU);

        assertFalse(joc.isNivellCompletat());
    }

    /**
     * Cas de prova: dues caixes sobre destins compatibles (VERD sobre VERD i
     * CAP sobre un desti CAP).
     * Tecnica: Caixa Blanca - path coverage, cami Q5.
     * Resultat esperat: true.
     */
    @Test
    void testIsNivellCompletatTotesBenColocadesCamiQ5() {
        Tauler tauler = new Tauler(1, 4);
        Posicio desti1 = new Posicio(0, 2);
        Posicio desti2 = new Posicio(0, 3);
        tauler.setCasella(desti1, new Casella(TipusCasella.DESTI, ColorSokoban.VERD));
        tauler.setCasella(desti2, new Casella(TipusCasella.DESTI, ColorSokoban.CAP));
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(desti1, new Caixa(ColorSokoban.VERD));
        caixes.put(desti2, new Caixa(ColorSokoban.CAP));
        carregar(tauler, new Posicio(0, 0), caixes);

        assertTrue(joc.isNivellCompletat());
    }

    /**
     * Cas de prova: compatibilitat de colors entre caixa i desti.
     * Tecnica: Caixa Blanca - decisio/condicio (n. 3) de
     *   colorCaixa != CAP && colorDesti != CAP && colorCaixa != colorDesti
     * amb C1 = (colorCaixa != CAP), C2 = (colorDesti != CAP),
     * C3 = (colorCaixa != colorDesti):
     *   caixa CAP     sobre desti BLAU     -> C1 = F            -> decisio F -> completat
     *   caixa VERMELL sobre desti CAP      -> C1 = T, C2 = F    -> decisio F -> completat
     *   caixa VERMELL sobre desti VERMELL  -> C1 = T, C2 = T, C3 = F -> decisio F -> completat
     *   caixa VERMELL sobre desti BLAU     -> C1 = T, C2 = T, C3 = T -> decisio T -> no completat
     * Cada condicio es fa falsa per separat i hi ha un cas amb les tres certes.
     */
    @Test
    void testIsNivellCompletatDecisioCondicioColors() {
        nivellAmbCaixaSobreDesti(ColorSokoban.CAP, ColorSokoban.BLAU);
        assertTrue(joc.isNivellCompletat());

        nivellAmbCaixaSobreDesti(ColorSokoban.VERMELL, ColorSokoban.CAP);
        assertTrue(joc.isNivellCompletat());

        nivellAmbCaixaSobreDesti(ColorSokoban.VERMELL, ColorSokoban.VERMELL);
        assertTrue(joc.isNivellCompletat());

        nivellAmbCaixaSobreDesti(ColorSokoban.VERMELL, ColorSokoban.BLAU);
        assertFalse(joc.isNivellCompletat());
    }

    // ---------------------------------------------------------------------
    // Loop testing (bucle simple) d'isNivellCompletat: for sobre caixes.entrySet()
    // ---------------------------------------------------------------------

    /**
     * Inicia un nivell d'1 fila amb n caixes CAP, cadascuna sobre el seu desti.
     * Si posMalColocada >= 0, la caixa d'aquesta columna es deixa sobre TERRA.
     */
    private void nivellAmbNCaixes(int n, int posMalColocada) {
        Tauler tauler = new Tauler(1, n + 1);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        for (int c = 1; c <= n; c++) {
            Posicio pos = new Posicio(0, c);
            if (c - 1 != posMalColocada) {
                tauler.setCasella(pos, new Casella(TipusCasella.DESTI));
            }
            caixes.put(pos, new Caixa(ColorSokoban.CAP));
        }
        carregar(tauler, new Posicio(0, 0), caixes);
    }

    /**
     * Cas de prova: el bucle recorre 1, 2 i n (5) caixes, totes ben col·locades.
     * Tecnica: Caixa Blanca - loop testing de bucle simple
     * (1 iteracio, 2 iteracions i un valor tipic m = 5).
     * El cas de 0 iteracions no es pot donar: si no hi ha caixes,
     * l'if (caixes.isEmpty()) retorna false abans d'entrar al bucle
     * (es el cami Q2, provat a testIsNivellCompletatSenseCaixesCamiQ2).
     * El bucle no te un maxim d'iteracions definit, de manera que no hi ha
     * casos n-1, n i n+1.
     * Resultat esperat: true (el bucle fa totes les iteracions i surt pel final).
     */
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 5})
    void testIsNivellCompletatLoopTotesBenColocades(int numCaixes) {
        nivellAmbNCaixes(numCaixes, -1);

        assertEquals(numCaixes, joc.getCaixes().size());
        assertTrue(joc.isNivellCompletat());
    }

    /**
     * Cas de prova: el bucle recorre 1, 2 i 5 caixes i una d'elles es fora de desti.
     * Tecnica: Caixa Blanca - loop testing de bucle simple (variant amb la
     * sortida anticipada del bucle per return false).
     * Les caixes es guarden en un HashMap, que no garanteix l'ordre de recorregut;
     * per assegurar que la caixa mal col·locada es tambe l'ultima que es visita,
     * es prova en totes les posicions rellevants (primera, del mig i ultima).
     * Resultat esperat: false sigui quina sigui la iteracio en que es troba.
     */
    @ParameterizedTest
    @CsvSource({
        "1, 0",
        "2, 0",
        "2, 1",
        "5, 0",
        "5, 2",
        "5, 4"
    })
    void testIsNivellCompletatLoopUnaMalColocada(int numCaixes, int posMalColocada) {
        nivellAmbNCaixes(numCaixes, posMalColocada);

        assertEquals(numCaixes, joc.getCaixes().size());
        assertFalse(joc.isNivellCompletat());
    }
}
