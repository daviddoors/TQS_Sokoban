package project.tqs.cat.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import project.tqs.cat.model.Caixa;
import project.tqs.cat.model.ColorSokoban;
import project.tqs.cat.model.Posicio;
import project.tqs.cat.model.Tauler;

/**
 * Proves unitaries per a la vista grafica Swing (VistaSwingSokoban).
 */
class VistaSwingSokobanTest {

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

    @Test
    void testMostrarVictoriaActualitzaMissatgeAmbPassos() {
        VistaSwingSokoban vista = new VistaSwingSokoban(false);

        vista.mostrarVictoria(12);

        assertEquals("Nivell completat en 12 passos!", vista.getUltimMissatge());
    }
}