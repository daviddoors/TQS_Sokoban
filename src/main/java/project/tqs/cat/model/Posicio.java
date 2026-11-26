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
    
    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (getClass() != obj.getClass()) {
            return false;
        }

        Posicio altra = (Posicio) obj;
        boolean mateixaFila = (fila == altra.fila);
        boolean mateixaColumna = (columna == altra.columna);

        boolean sonIguals = mateixaFila && mateixaColumna;
        return sonIguals;
    }
    
    public Posicio moure(Direccio dir)
    {
    	int novaFila = fila;
    	int novaColumna = columna;
    	
    	if(dir == Direccio.AMUNT)
    	{
            novaFila = fila - 1;
    	}
    	
    	if (dir == Direccio.AVALL) {
            novaFila = fila + 1;
        }

        if (dir == Direccio.ESQUERRA) {
            novaColumna = columna - 1;
        }

        if (dir == Direccio.DRETA) {
            novaColumna = columna + 1;
        }
    	Posicio resultat = new Posicio(novaFila, novaColumna);
    	return resultat;
    	
    	
    }
    
    @Override
    public int hashCode() {
        int codi = 31 * fila + columna;
        return codi;
    }
}