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
}
