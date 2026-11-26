package project.tqs.cat.model;

/**
 * Representa una caixa del joc amb un color assignat.
 *
 * Contracte de la classe:
 * - Invariant: color != null
 */
public class Caixa {
    private ColorSokoban color;
    private boolean enfonsada;

    /**
     * Constructor de Caixa.
     *
     * @pre nouColor != null
     * @post getColor() == nouColor && !isEnfonsada()
     */
    
    public Caixa(ColorSokoban nouColor) {
    	if (nouColor == null) {
            throw new IllegalArgumentException("El color de la caixa no pot ser nul");
        }
        color = nouColor;
        enfonsada = false;
    }

    public ColorSokoban getColor() {
        return color;
    }

    public boolean isEnfonsada() {
        return enfonsada;
    }
    
    /**
     * Marca la caixa com a enfonsada en un forat.
     *
     * @pre !isEnfonsada()
     * @post isEnfonsada() == true
     */
    
    public void enfonsar() {
    	if (enfonsada) {
            throw new IllegalStateException("La caixa ja esta enfonsada");
        }
        enfonsada = true;
    }
}