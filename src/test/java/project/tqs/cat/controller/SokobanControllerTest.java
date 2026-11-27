package project.tqs.cat.controller;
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
import project.tqs.cat.model.mocks.AudioPlayerMock;
import project.tqs.cat.model.mocks.NivellLoaderMock;
import project.tqs.cat.view.VistaSokoban;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import project.tqs.cat.model.Direccio;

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

    @Test
    void testIniciarJocDibuixaTauler() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);

        controller.iniciarJoc(1);

        verify(vistaMock).dibuixarTauler(eq(tauler), any(), any());
    }
    
    @Test
    void testProcessarOrdreDesferActualitzaVista() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);
        when(historialMock.desferUltimMoviment()).thenReturn(Direccio.AMUNT);

        controller.iniciarJoc(1);
        controller.processarOrdre("DESFER");

        verify(vistaMock, times(2)).dibuixarTauler(eq(tauler), any(), any());
    }
    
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
    
    @Test
    void testProcessarOrdreDesconegudaMostraMissatge() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);

        controller.iniciarJoc(1);
        controller.processarOrdre("SALTAR");

        verify(vistaMock).mostrarMissatge("Ordre no reconeguda: SALTAR");
    }
    
    @Test
    void testContracteConstructorIPrecondicionsOrdre() {
        assertThrows(IllegalArgumentException.class, () -> new SokobanController(null, vistaMock));
        assertThrows(IllegalArgumentException.class, () -> new SokobanController(model, null));
        assertThrows(IllegalArgumentException.class, () -> controller.processarOrdre(null));
        assertThrows(IllegalArgumentException.class, () -> controller.processarOrdre("   "));
    }
    
    @Test
    void testProcessarOrdreDesferSenseMovimentsMostraMissatge() {
        Tauler tauler = new Tauler(4, 4);
        loaderMock.afegirNivell(1, tauler);
        when(historialMock.desferUltimMoviment()).thenReturn(null);

        controller.iniciarJoc(1);
        controller.processarOrdre("DESFER");

        verify(vistaMock).mostrarMissatge("No hi ha cap moviment per desfer");
    }
    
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
}