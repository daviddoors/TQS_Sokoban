package project.tqs.cat.model;

/**
 * Desa les puntuacions dels jugadors (fitxer, base de dades...).
 */
public interface ScoreRepository {

    /**
     * Desa la puntuacio d'una partida.
     *
     * @param nivell nivell jugat
     * @param passos nombre de moviments fets
     * @param jugador nom del jugador
     * @return true si s'ha desat correctament
     */
    boolean desarPuntuacio(int nivell, int passos, String jugador);
}
