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
}
