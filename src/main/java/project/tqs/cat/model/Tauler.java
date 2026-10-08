package project.tqs.cat.model;

/*
 * Representa la cuadrícula bidimensional del nivel del juego.
 * Encapsula las dimensiones del mapa (files y columnes) y las posiciones de las celdas donde interactúan los elementos.
 * Ofrece métodos básicos como getFiles() y getColumnes() para consultar el tamaño del tablero
 * */

public class Tauler {

    private int files;
    private int columnes;

    public Tauler(int numFiles, int numColumnes) {
        files = numFiles;
        columnes = numColumnes;
    }

    public int getFiles() {
        return files;
    }

    public int getColumnes() {
        return columnes;
    }
    
    public boolean esPosicioValida(int fila, int columna) {
        return fila >= 0 && fila < files && columna >= 0 && columna < columnes;
    }
}