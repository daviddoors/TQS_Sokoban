package project.tqs.cat.view;

import java.util.Map;

import project.tqs.cat.model.Caixa;
import project.tqs.cat.model.Posicio;
import project.tqs.cat.model.Tauler;

/**
 * Interficie de la Vista del joc Sokoban.
 * Permet desacoplar el Controlador de la interficie grafica i fer proves amb Mockito.
 */

public interface VistaSokoban {

	/**
     * Dibuixa o actualitza el tauler amb l'estat actual de la partida.
     *
     * @param tauler tauler del nivell actual
     * @param posJugador posicio actual del jugador
     * @param caixes mapa de caixes actives al tauler
     */
    void dibuixarTauler(Tauler tauler, Posicio posJugador, Map<Posicio, Caixa> caixes);
    
    /**
     * Mostra un missatge informatiu o d'error a l'usuari.
     *
     * @param missatge text a mostrar
     */
    
    void mostrarMissatge(String missatge);
    
    /**
     * Mostra la pantalla o missatge de victoria en acabar un nivell.
     *
     * @param passos nombre total de moviments realitzats
     */

    void mostrarVictoria(int passos);
}