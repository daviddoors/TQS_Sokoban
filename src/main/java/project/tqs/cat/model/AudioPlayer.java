package project.tqs.cat.model;

/**
 * Reprodueix els efectes de so del joc.
 * Es una interficie perque els tests no depenguin del sistema d'audio.
 */
public interface AudioPlayer {

    /**
     * Reprodueix l'efecte de so indicat.
     *
     * @param nomEfecte nom de l'efecte (p. ex. "inici_nivell", "desfer", "victoria")
     */
    void reproduirEfecte(String nomEfecte);
}
