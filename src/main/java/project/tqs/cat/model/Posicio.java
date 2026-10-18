package project.tqs.cat.model;

/**
 * Representa una coordenada bidimensional al tauler.
 * 
 * Contracte:
 * - Invariant: fila >= 0 && columna >= 0
 */
public class Posicio {
    private int fila;
    private int columna;

    /**
     * Constructor bàsic de Posicio.
     * 
     * @pre numFila >= 0 && numColumna >= 0
     * @post getFila() == numFila && getColumna() == numColumna
     */
    public Posicio(int numFila, int numColumna) {
    	if (numFila < 0 || numColumna < 0) {
            throw new IllegalArgumentException("Les coordenades no poden ser negatives");
        }
        fila = numFila;
        columna = numColumna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }
}