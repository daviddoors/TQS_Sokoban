package project.tqs.cat.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import project.tqs.cat.model.mocks.AudioPlayerMock;
import project.tqs.cat.model.mocks.NivellLoaderMock;

import java.util.HashMap;
import java.util.Map;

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

    /**
     * Cas de prova: Desfer l'ultim moviment quan l'historial en te.
     * Tecnica: Mock object amb Mockito (HistorialMoviments). Es programa
     * el mock perque retorni una direccio i despres es verifica la interaccio.
     * Resultat esperat: retorna true, es demana l'ultim moviment una vegada
     * i es reprodueix l'efecte "desfer".
     */
    @Test
    void testDesferMovimentAmbHistorial() {
        loader.afegirNivell(1, new Tauler(5, 5));
        joc.iniciarNivell(1);
        when(historial.desferUltimMoviment()).thenReturn(Direccio.AMUNT);

        assertTrue(joc.desferMoviment());

        verify(historial, times(1)).desferUltimMoviment();
        assertEquals("desfer", audio.getUltimEfecte());
    }

    /**
     * Cas de prova: Desfer amb l'historial buit.
     * Tecnica: Mock object amb Mockito + Caixa Negra - valor limit (historial
     * amb 0 moviments: el mock retorna null).
     * Resultat esperat: retorna false i no es reprodueix el so de desfer.
     */
    @Test
    void testDesferMovimentHistorialBuit() {
        loader.afegirNivell(1, new Tauler(5, 5));
        joc.iniciarNivell(1);
        when(historial.desferUltimMoviment()).thenReturn(null);

        assertFalse(joc.desferMoviment());

        verify(historial).desferUltimMoviment();
        assertEquals("inici_nivell", audio.getUltimEfecte());
    }

    /**
     * Cas de prova: El nombre de moviments es el que indica l'historial.
     * Tecnica: Mock object amb Mockito (stub de getQuantitatPassos) +
     * Caixa Negra - valor limit (0) i valor tipic (12).
     */
    @Test
    void testGetMovimentsDelegaEnHistorial() {
        when(historial.getQuantitatPassos()).thenReturn(0);
        assertEquals(0, joc.getMoviments());

        when(historial.getQuantitatPassos()).thenReturn(12);
        assertEquals(12, joc.getMoviments());
    }

    /**
     * Cas de prova: Desfer abans d'haver iniciat cap nivell.
     * Tecnica: Disseny per Contracte (precondicio: hi ha un nivell iniciat) +
     * Mock object amb Mockito: es verifica amb never() que no s'ha tocat l'historial.
     */
    @Test
    void testDesferSenseNivellIniciat() {
        assertThrows(IllegalStateException.class, () -> joc.desferMoviment());

        verify(historial, never()).desferUltimMoviment();
        assertTrue(audio.getEfectes().isEmpty());
    }

    /**
     * Cas de prova: En acabar la partida es desa la puntuacio.
     * Tecnica: Mock objects amb Mockito (ScoreRepository i HistorialMoviments).
     * Es programa el nombre de passos de l'historial i el resultat del repositori,
     * i es verifica que el repositori rep exactament (nivell, passos, jugador).
     * Resultat esperat: retorna true, la partida queda finalitzada i sona "victoria".
     */
    @Test
    void testFinalitzarPartidaDesaPuntuacio() {
        loader.afegirNivell(2, new Tauler(5, 5));
        joc.iniciarNivell(2);
        when(historial.getQuantitatPassos()).thenReturn(7);
        when(repo.desarPuntuacio(2, 7, "David")).thenReturn(true);

        assertFalse(joc.isPartidaFinalitzada());
        assertTrue(joc.finalitzarPartida("David"));

        verify(repo, times(1)).desarPuntuacio(2, 7, "David");
        assertTrue(joc.isPartidaFinalitzada());
        assertEquals("victoria", audio.getUltimEfecte());
    }

    /**
     * Cas de prova: Precondicions de finalitzarPartida.
     * Tecnica: Disseny per Contracte + Mock object amb Mockito
     * (verifyNoInteractions: amb dades no valides no s'ha d'accedir al repositori).
     * Particions no valides: sense nivell iniciat, jugador null, jugador buit,
     * jugador nomes amb espais.
     */
    @Test
    void testFinalitzarPartidaContracte() {
        assertThrows(IllegalStateException.class, () -> joc.finalitzarPartida("David"));

        loader.afegirNivell(1, new Tauler(5, 5));
        joc.iniciarNivell(1);
        assertThrows(IllegalArgumentException.class, () -> joc.finalitzarPartida(null));
        assertThrows(IllegalArgumentException.class, () -> joc.finalitzarPartida(""));
        assertThrows(IllegalArgumentException.class, () -> joc.finalitzarPartida("   "));

        verifyNoInteractions(repo);
        assertFalse(joc.isPartidaFinalitzada());
    }

    /**
     * Cas de prova: No es pot finalitzar dues vegades la mateixa partida.
     * Tecnica: Mock object amb Mockito - es verifica que el repositori
     * nomes rep una crida encara que es demani finalitzar dues vegades.
     */
    @Test
    void testFinalitzarPartidaDuesVegades() {
        loader.afegirNivell(1, new Tauler(5, 5));
        joc.iniciarNivell(1);
        when(historial.getQuantitatPassos()).thenReturn(3);
        when(repo.desarPuntuacio(1, 3, "Ali")).thenReturn(true);

        joc.finalitzarPartida("Ali");
        assertThrows(IllegalStateException.class, () -> joc.finalitzarPartida("Ali"));

        verify(repo, times(1)).desarPuntuacio(1, 3, "Ali");
    }

    /**
     * Cas de prova: El repositori no pot desar la puntuacio (p. ex. fitxer bloquejat).
     * Tecnica: Mock object amb Mockito que simula un error (retorna false).
     * Resultat esperat: retorna false, la partida queda igualment finalitzada
     * i es reprodueix l'efecte "error_desar" en lloc de "victoria".
     */
    @Test
    void testFinalitzarPartidaErrorDesant() {
        loader.afegirNivell(1, new Tauler(5, 5));
        joc.iniciarNivell(1);
        when(historial.getQuantitatPassos()).thenReturn(4);
        when(repo.desarPuntuacio(1, 4, "David")).thenReturn(false);

        assertFalse(joc.finalitzarPartida("David"));

        assertTrue(joc.isPartidaFinalitzada());
        assertEquals("error_desar", audio.getUltimEfecte());
    }
    
    /**
     * Cas de prova: Moure el jugador a una casella lliure.
     * Tecnica: Caixa Blanca - cami P4 + Mock object (NivellLoaderMock i Mockito
     * per verificar que es registra el moviment a HistorialMoviments).
     */
    
    @Test
    void testMoureJugadorACasellaBuidaActualitzaPosicioIRegistraHistorial() {
        Tauler tauler = new Tauler(4, 4);
        Posicio inici = new Posicio(1, 1);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        loader.afegirNivellComplet(1, tauler, inici, caixes);

        joc.iniciarNivell(1);
        boolean mogut = joc.moureJugador(Direccio.DRETA);

        assertTrue(mogut);
        assertEquals(new Posicio(1, 2), joc.getPosicioJugador());
        verify(historial).registrarMoviment(Direccio.DRETA);
    }
    
    /**
     * Cas de prova: Empènyer una caixa cap a una casella buida.
     * Tecnica: Caixa Blanca - cami P9 + Caixa Negra - Particio Equivalent Valida
     * (el jugador avanca i la caixa es desplaca una casella en la mateixa direccio).
     */
    
    @Test
    void testMoureJugadorEmpenyCaixaACasellaBuida() {
        Tauler tauler = new Tauler(4, 4);
        Posicio iniciJugador = new Posicio(1, 1);
        Posicio posCaixa = new Posicio(1, 2);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(posCaixa, new Caixa(ColorSokoban.CAP));
        loader.afegirNivellComplet(1, tauler, iniciJugador, caixes);

        joc.iniciarNivell(1);
        boolean mogut = joc.moureJugador(Direccio.DRETA);

        assertTrue(mogut);
        assertEquals(new Posicio(1, 2), joc.getPosicioJugador());
        assertFalse(joc.getCaixes().containsKey(new Posicio(1, 2)));
        assertTrue(joc.getCaixes().containsKey(new Posicio(1, 3)));
    }
    
    /**
     * Cas de prova: Comprovar victoria quan la caixa arriba al desti.
     * Tecnica: Caixa Negra - Particio Equivalent Valida (caixa sense color CAP
     * sobre desti sense color CAP).
     */
    
    @Test
    void testIsNivellCompletatQuanTotesLesCaixesSonADesti() {
        Tauler tauler = new Tauler(3, 5);
        tauler.setCasella(new Posicio(1, 3), new Casella(TipusCasella.DESTI));
        Posicio iniciJugador = new Posicio(1, 1);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(new Posicio(1, 2), new Caixa(ColorSokoban.CAP));
        loader.afegirNivellComplet(1, tauler, iniciJugador, caixes);

        joc.iniciarNivell(1);
        assertFalse(joc.isNivellCompletat());

        joc.moureJugador(Direccio.DRETA);
        assertTrue(joc.isNivellCompletat());
    }
    
    /**
     * Cas de prova: Caixa de color sobre un desti d'un color diferent.
     * Tecnica: Caixa Negra - Particio Equivalent No Valida (VERMELL sobre BLAU
     * no completa el nivell).
     */
    
    @Test
    void testIsNivellCompletatRequereixMateixColorCaixaIDesti() {
        Tauler tauler = new Tauler(3, 5);
        tauler.setCasella(new Posicio(1, 3), new Casella(TipusCasella.DESTI, ColorSokoban.BLAU));
        Posicio iniciJugador = new Posicio(1, 1);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(new Posicio(1, 2), new Caixa(ColorSokoban.VERMELL));
        loader.afegirNivellComplet(1, tauler, iniciJugador, caixes);

        joc.iniciarNivell(1);
        joc.moureJugador(Direccio.DRETA);

        assertFalse(joc.isNivellCompletat());
    }
    
    /**
     * Cas de prova: Empènyer una caixa dins d'un forat buit crea un pont.
     * Tecnica: Caixa Blanca - cami P6 + Caixa Negra - Particio Equivalent Valida
     * (la caixa desapareix, FORAT_BUIT passa a FORAT_OMPLERT i es transitable).
     */
    
    @Test
    void testEmpenyerCaixaAForatTapaElForatIPermetPassar() {
        Tauler tauler = new Tauler(3, 5);
        Posicio posForat = new Posicio(1, 3);
        tauler.setCasella(posForat, new Casella(TipusCasella.FORAT_BUIT));
        Posicio iniciJugador = new Posicio(1, 1);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(new Posicio(1, 2), new Caixa(ColorSokoban.CAP));
        loader.afegirNivellComplet(1, tauler, iniciJugador, caixes);

        joc.iniciarNivell(1);
        boolean empenta = joc.moureJugador(Direccio.DRETA);
        boolean creuarForat = joc.moureJugador(Direccio.DRETA);

        assertTrue(empenta);
        assertTrue(joc.getCaixes().isEmpty());
        assertTrue(creuarForat);
        assertEquals(posForat, joc.getPosicioJugador());
    }
    
    /**
     * Cas de prova: Desfer un moviment que havia empès una caixa.
     * Tecnica: Mock object amb Mockito (HistorialMoviments) + Caixa Negra -
     * Particio Equivalent Valida (restaura posicio del jugador i de la caixa).
     */
    
    @Test
    void testDesferMovimentRestauraPosicioJugadorICaixa() {
        Tauler tauler = new Tauler(3, 5);
        Posicio iniciJugador = new Posicio(1, 1);
        Posicio posCaixaInicial = new Posicio(1, 2);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(posCaixaInicial, new Caixa(ColorSokoban.VERMELL));
        loader.afegirNivellComplet(1, tauler, iniciJugador, caixes);

        when(historial.desferUltimMoviment()).thenReturn(Direccio.DRETA);
        joc.iniciarNivell(1);
        joc.moureJugador(Direccio.DRETA);
        boolean desfet = joc.desferMoviment();

        assertTrue(desfet);
        assertEquals(iniciJugador, joc.getPosicioJugador());
        assertTrue(joc.getCaixes().containsKey(posCaixaInicial));
    }
}
