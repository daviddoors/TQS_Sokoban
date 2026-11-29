package project.tqs.cat.controller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import project.tqs.cat.model.HistorialMoviments;
import project.tqs.cat.model.JocSokoban;
import project.tqs.cat.model.ScoreRepository;
import project.tqs.cat.model.Tauler;
import project.tqs.cat.model.TipusCasella;
import project.tqs.cat.model.mocks.AudioPlayerMock;
import project.tqs.cat.model.mocks.NivellLoaderMock;
import project.tqs.cat.view.VistaSokoban;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import project.tqs.cat.model.Direccio;

import java.util.HashMap;
import java.util.Map;

import project.tqs.cat.model.Caixa;
import project.tqs.cat.model.Casella;
import project.tqs.cat.model.ColorSokoban;
import project.tqs.cat.model.Posicio;

/**
 * Suite de proves unitaries per a SokobanController.
 * Aplica Mockito sobre VistaSokoban (Mock 5) per verificar les interaccions amb la vista.
 */

@ExtendWith(MockitoExtension.class)
class SokobanControllerTest {

    @Mock
    private VistaSokoban vistaMock;

    private NivellLoaderMock loaderMock;
    private AudioPlayerMock audioMock;
    private ScoreRepository repoMock;
    private HistorialMoviments historialMock;
    private JocSokoban model;
    private SokobanController controller;

    @BeforeEach
    void setUp() {
        loaderMock = new NivellLoaderMock();
        audioMock = new AudioPlayerMock();
        repoMock = mock(ScoreRepository.class);
        historialMock = mock(HistorialMoviments.class);
        model = new JocSokoban(loaderMock, audioMock, repoMock, historialMock);
        controller = new SokobanController(model, vistaMock);
    }
    
    /**
     * Cas de prova: Iniciar un nivell valid actualitza la vista dibuixant el tauler.
     * Tecnica: Particio equivalent valida i verificacio d'interaccio amb Mockito.
     */

    @Test
    void testIniciarJocDibuixaTauler() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);

        controller.iniciarJoc(1);

        verify(vistaMock).dibuixarTauler(eq(tauler), any(), any());
    }
    
    /**
     * Cas de prova: Processar l'ordre DESFER amb moviments previs redibuixa el tauler.
     * Tecnica: Cobertura de decisions (branca desfet == true) i verify(..., times(2)).
     */
    
    @Test
    void testProcessarOrdreDesferActualitzaVista() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);
        when(historialMock.desferUltimMoviment()).thenReturn(Direccio.AMUNT);

        controller.iniciarJoc(1);
        controller.processarOrdre("DESFER");

        verify(vistaMock, times(2)).dibuixarTauler(eq(tauler), any(), any());
    }
    
    /**
     * Cas de prova: Processar l'ordre FINALITZAR desant la puntuacio mostra la victoria.
     * Tecnica: Cobertura de decisions (branca desat == true) i verificacio amb Mockito.
     */
    
    @Test
    void testProcessarOrdreFinalitzarMostraVictoria() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);
        when(historialMock.getQuantitatPassos()).thenReturn(7);
        when(repoMock.desarPuntuacio(1, 7, "Jugador1")).thenReturn(true);

        controller.iniciarJoc(1);
        controller.processarOrdre("FINALITZAR");

        verify(vistaMock).mostrarVictoria(7);
    }
    
    /**
     * Cas de prova: Processar una ordre no reconeguda mostra un missatge d'avis a la vista.
     * Tecnica: Particio equivalent invalida (ordre desconeguda) i cobertura de branca else.
     */
    
    @Test
    void testProcessarOrdreDesconegudaMostraMissatge() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);

        controller.iniciarJoc(1);
        controller.processarOrdre("SALTAR");

        verify(vistaMock).mostrarMissatge("Ordre no reconeguda: SALTAR");
    }
    
    /**
     * Cas de prova: Validacio de precondicions de Programacio per Contracte.
     * Tecnica: Valors frontera / entrades nul·les o en blanc.
     */
    
    @Test
    void testContracteConstructorIPrecondicionsOrdre() {
        assertThrows(IllegalArgumentException.class, () -> new SokobanController(null, vistaMock));
        assertThrows(IllegalArgumentException.class, () -> new SokobanController(model, null));
        assertThrows(IllegalArgumentException.class, () -> controller.processarOrdre(null));
        assertThrows(IllegalArgumentException.class, () -> controller.processarOrdre("   "));
    }
    
    /**
     * Cas de prova: Processar DESFER sense moviments previs informa l'usuari.
     * Tecnica: Cobertura de decisions (branca desfet == false).
     */
    
    @Test
    void testProcessarOrdreDesferSenseMovimentsMostraMissatge() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);
        when(historialMock.desferUltimMoviment()).thenReturn(null);

        controller.iniciarJoc(1);
        controller.processarOrdre("DESFER");

        verify(vistaMock).mostrarMissatge("No hi ha cap moviment per desfer");
    }
    
    /**
     * Cas de prova: Processar FINALITZAR quan falla el repositori mostra missatge d'error.
     * Tecnica: Cobertura de decisions (branca desat == false) i simulacio d'error.
     */
    
    @Test
    void testProcessarOrdreFinalitzarErrorDesarMostraMissatge() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);
        when(historialMock.getQuantitatPassos()).thenReturn(3);
        when(repoMock.desarPuntuacio(1, 3, "Jugador1")).thenReturn(false);

        controller.iniciarJoc(1);
        controller.processarOrdre("FINALITZAR");

        verify(vistaMock).mostrarMissatge("Error en desar la puntuacio");
    }
    
    /**
     * Cas de prova: Processar una ordre de moviment valid redibuixa el tauler amb la nova posicio.
     * Tecnica: Verificacio d'interaccio amb Mockito en moure el jugador.
     */
    @Test
    void testProcessarOrdreMovimentRedibuixaTauler() {
        Tauler tauler = new Tauler(4, 4);
        Posicio inici = new Posicio(1, 1);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        loaderMock.afegirNivellComplet(1, tauler, inici, caixes);

        controller.iniciarJoc(1);
        controller.processarOrdre("DRETA");

        verify(vistaMock).dibuixarTauler(eq(tauler), eq(new Posicio(1, 2)), any());
    }
    
    /**
     * Cas de prova: Completar un nivell fa que el controlador avanci al seguent.
     * Tecnica: Cobertura de decisions (branca isNivellCompletat == true) i
     * integracio amb NivellLoaderMock.
     */
    
    @Test
    void testCompletarNivellAvancaAlSeguentNivell() {
        Tauler tauler1 = new Tauler(3, 5);
        tauler1.setCasella(new Posicio(1, 3), new Casella(TipusCasella.DESTI));
        Map<Posicio, Caixa> caixes1 = new HashMap<>();
        caixes1.put(new Posicio(1, 2), new Caixa(ColorSokoban.CAP));
        loaderMock.afegirNivellComplet(1, tauler1, new Posicio(1, 1), caixes1);

        Tauler tauler2 = new Tauler(4, 4);
        loaderMock.afegirNivellComplet(2, tauler2, new Posicio(1, 1), new HashMap<>());

        controller.iniciarJoc(1);
        controller.processarOrdre("DRETA");

        assertEquals(2, model.getNivellActual());
    }
    
    /**
     * Cas de prova: Processar l'ordre REINICIAR recarrega el nivell actual.
     * Tecnica: Caixa Negra - Particio Equivalent Valida (ordre "REINICIAR")
     * i restauracio de l'estat inicial del model.
     */
    
    @Test
    void testProcessarOrdreReiniciarTornaACarregarElNivellActual() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivellComplet(2, tauler, new Posicio(1, 1), new HashMap<>());

        controller.iniciarJoc(2);
        controller.processarOrdre("DRETA");
        controller.processarOrdre("REINICIAR");

        assertEquals(new Posicio(1, 1), model.getPosicioJugador());
        assertEquals(2, model.getNivellActual());
    }
}