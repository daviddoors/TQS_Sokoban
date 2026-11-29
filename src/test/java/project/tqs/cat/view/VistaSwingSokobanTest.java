package project.tqs.cat.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import project.tqs.cat.controller.SokobanController;
import project.tqs.cat.model.Caixa;
import project.tqs.cat.model.ColorSokoban;
import project.tqs.cat.model.Posicio;
import project.tqs.cat.model.Tauler;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Proves unitaries per a la vista grafica Swing (VistaSwingSokoban).
 */
class VistaSwingSokobanTest {
	
	/**
     * Cas de prova: Actualitzacio de l'estat intern de la Vista Swing.
     * Tecnica: Caixa Negra - Particio Equivalent Valida (dibuixarTauler i
     * mostrarMissatge desen el tauler, jugador i text rebuts).
     */

    @Test
    void testDibuixarTaulerIMostrarMissatgeActualitzaEstat() {
        VistaSwingSokoban vista = new VistaSwingSokoban(false);
        Tauler tauler = new Tauler(3, 3);
        Posicio jugador = new Posicio(1, 1);
        Map<Posicio, Caixa> caixes = new HashMap<>();
        caixes.put(new Posicio(1, 2), new Caixa(ColorSokoban.VERMELL));

        vista.dibuixarTauler(tauler, jugador, caixes);
        vista.mostrarMissatge("Moviment realitzat");

        assertNotNull(vista.getTaulerActual());
        assertEquals(jugador, vista.getPosicioJugadorActual());
        assertEquals("Moviment realitzat", vista.getUltimMissatge());
    }
    
    /**
     * Cas de prova: Format del missatge de victoria amb el nombre de passos.
     * Tecnica: Caixa Negra - Particio Equivalent Valida.
     */

    @Test
    void testMostrarVictoriaActualitzaMissatgeAmbPassos() {
        VistaSwingSokoban vista = new VistaSwingSokoban(false);

        vista.mostrarVictoria(12);

        assertEquals("Nivell completat en 12 passos!", vista.getUltimMissatge());
    }
    
    /**
     * Cas de prova: Pulsacio de la tecla fletxa dreta a la Vista.
     * Tecnica: Mock object amb Mockito (mock de SokobanController per verificar
     * que gestionarTecla(VK_RIGHT) delega l'ordre "DRETA").
     */
    
    @Test
    void testTeclaDretaEnviaOrdreDretaAlControlador() {
        VistaSwingSokoban vista = new VistaSwingSokoban(false);
        SokobanController controllerMock = mock(SokobanController.class);
        vista.setControlador(controllerMock);

        vista.gestionarTecla(KeyEvent.VK_RIGHT);

        verify(controllerMock).processarOrdre("DRETA");
    }
}