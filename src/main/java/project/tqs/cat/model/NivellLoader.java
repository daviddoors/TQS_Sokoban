package project.tqs.cat.model;

import java.util.Map;

/**
 * Carrega els nivells del joc (per exemple, des d'un fitxer de text).
 * Es una interficie perque JocSokoban es pugui provar amb un mock
 * sense dependre de fitxers reals.
 */
public interface NivellLoader {

    /**
     * Carrega el tauler del nivell indicat.
     *
     * @param idNivell identificador del nivell (> 0)
     * @return el tauler del nivell, o null si el nivell no existeix
     */
    Tauler carregarNivell(int idNivell);
    
    /**
     * Retorna la posicio inicial del jugador al nivell carregat.
     *
     * @param idNivell identificador del nivell
     * @return posicio del jugador, o null si no s'ha definit
     */
    default Posicio getPosicioJugador(int idNivell) {
        return null;
    }

    /**
     * Retorna el mapa de caixes del nivell carregat.
     *
     * @param idNivell identificador del nivell
     * @return mapa posicio-caixa, o null si no n'hi ha
     */
    default Map<Posicio, Caixa> getCaixes(int idNivell) {
        return null;
    }
}
