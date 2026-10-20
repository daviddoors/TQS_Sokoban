package project.tqs.cat.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import project.tqs.cat.model.mocks.AudioPlayerMock;
import project.tqs.cat.model.mocks.NivellLoaderMock;

/**
 * Tests de JocSokoban amb mock objects:
 *  - Mock 1 (manual):  NivellLoaderMock  -> substitueix la lectura de nivells.
 *  - Mock 2 (manual):  AudioPlayerMock   -> registra els sons en lloc de reproduir-los.
 *  - Mock 3 (Mockito): ScoreRepository   -> simula on es desen les puntuacions.
 *  - Mock 4 (Mockito): HistorialMoviments -> simula l'historial per desfer moviments.
 */
class JocSokobanTest {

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

    /**
     * Cas de prova: Iniciar un nivell existent.
     * Tecnica: Mock objects manuals (NivellLoaderMock i AudioPlayerMock) +
     * Caixa Negra - Particio Equivalent Valida (id de nivell existent).
     * Resultat esperat: el joc demana el nivell al loader una sola vegada,
     * fa servir el tauler retornat i reprodueix l'efecte "inici_nivell".
     */
    @Test
    void testIniciarNivellCarregaTauler() {
        Tauler taulerNivell1 = new Tauler(6, 8);
        loader.afegirNivell(1, taulerNivell1);

        joc.iniciarNivell(1);

        assertEquals(1, loader.getCrides());
        assertEquals(1, loader.getUltimIdDemanat());
        assertSame(taulerNivell1, joc.getTauler());
        assertEquals(1, joc.getNivellActual());
        assertEquals("inici_nivell", audio.getUltimEfecte());
    }

    /**
     * Cas de prova: Precondicions d'iniciarNivell.
     * Tecnica: Disseny per Contracte (idNivell > 0) + Caixa Negra - valor
     * frontera (0), immediat exterior (-1) i nivell inexistent (el mock retorna null).
     * Resultat esperat: excepcio i cap so reproduit.
     */
    @Test
    void testIniciarNivellContracte() {
        assertThrows(IllegalArgumentException.class, () -> joc.iniciarNivell(0));
        assertThrows(IllegalArgumentException.class, () -> joc.iniciarNivell(-1));
        // Amb id no valid no s'ha de consultar el loader
        assertEquals(0, loader.getCrides());

        // Nivell 99 no configurat al mock: el loader retorna null
        assertThrows(IllegalStateException.class, () -> joc.iniciarNivell(99));
        assertEquals(1, loader.getCrides());

        assertTrue(audio.getEfectes().isEmpty());
        assertNull(joc.getTauler());
    }

    /**
     * Cas de prova: El constructor no accepta dependencies nul·les.
     * Tecnica: Disseny per Contracte - precondicio del constructor
     * (una particio no valida per cada parametre).
     */
    @Test
    void testConstructorContracte() {
        assertThrows(IllegalArgumentException.class, () -> new JocSokoban(null, audio, repo, historial));
        assertThrows(IllegalArgumentException.class, () -> new JocSokoban(loader, null, repo, historial));
        assertThrows(IllegalArgumentException.class, () -> new JocSokoban(loader, audio, null, historial));
        assertThrows(IllegalArgumentException.class, () -> new JocSokoban(loader, audio, repo, null));
    }
}
