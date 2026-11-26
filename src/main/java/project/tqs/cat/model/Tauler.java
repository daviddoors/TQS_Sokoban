package project.tqs.cat.model;

/**
 * Representa la quadricula bidimensional del nivell de joc.
 *
 * Contracte de la classe:
 * - Invariant: files > 0 && columnes > 0
 */

public class Tauler {

    private int files;
    private int columnes;
    private Casella[][] graella;
    
    /**
     * Constructor de Tauler. Inicialitza totes les caselles com a TERRA.
     *
     * @pre numFiles > 0 && numColumnes > 0
     * @post getFiles() == numFiles && getColumnes() == numColumnes
     */

    public Tauler(int numFiles, int numColumnes) {
        if (numFiles <= 0 || numColumnes <= 0) {
            throw new IllegalArgumentException("Les dimensions del tauler han de ser superiors a 0");
        }
        files = numFiles;
        columnes = numColumnes;
        graella = new Casella[files][columnes];
        
        for (int f = 0; f < files; f++) {
            for (int c = 0; c < columnes; c++) {
                graella[f][c] = new Casella(TipusCasella.TERRA);
            }
        }
    }

    public int getFiles() {
        return files;
    }

    public int getColumnes() {
        return columnes;
    }
    
    public boolean esPosicioValida(int fila, int columna) {
    	boolean filaValida = (fila >= 0 && fila < files);
        boolean columnaValida = (columna >= 0 && columna < columnes);
        boolean dinsLimits = filaValida && columnaValida;
        return dinsLimits;
    }
    
    /**
     * Retorna la casella situada a la posicio indicada.
     *
     * @pre pos != null && esPosicioValida(pos.getFila(), pos.getColumna())
     * @post retorna la Casella emmagatzemada a la posicio
     */
    
    public Casella getCasella(Posicio pos) {
    	if (pos == null) {
            throw new IllegalArgumentException("La posicio no pot ser nul·la");
        }
        int fila = pos.getFila();
        int columna = pos.getColumna();
        if (!esPosicioValida(fila, columna)) {
            throw new IllegalArgumentException("La posicio esta fora dels limits del tauler");
        }
        Casella casella = graella[fila][columna];
        return casella;
    }
    
    /**
     * Assigna una casella a la posicio indicada del tauler.
     *
     * @pre pos != null && novaCasella != null && esPosicioValida(pos.getFila(), pos.getColumna())
     * @post getCasella(pos) == novaCasella
     */

    public void setCasella(Posicio pos, Casella novaCasella) {
    	if (pos == null) {
            throw new IllegalArgumentException("La posicio no pot ser nul·la");
        }
        if (novaCasella == null) {
            throw new IllegalArgumentException("La casella no pot ser nul·la");
        }
        int fila = pos.getFila();
        int columna = pos.getColumna();
        if (!esPosicioValida(fila, columna)) {
            throw new IllegalArgumentException("La posicio esta fora dels limits del tauler");
        }
        graella[fila][columna] = novaCasella;
    }
}