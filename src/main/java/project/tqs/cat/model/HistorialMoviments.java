package project.tqs.cat.model;

/**
 * Guarda l'historial de moviments de la partida per poder-los desfer.
 */
public interface HistorialMoviments {

    /** Afegeix un moviment a l'historial. */
    void registrarMoviment(Direccio dir);

    /**
     * Treu l'ultim moviment de l'historial.
     *
     * @return la direccio de l'ultim moviment, o null si l'historial es buit
     */
    Direccio desferUltimMoviment();

    /** @return nombre de moviments que hi ha a l'historial */
    int getQuantitatPassos();
}
