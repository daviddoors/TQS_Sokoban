package project.tqs.cat.model;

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
}
