package project.tqs.cat.model;

/**
 * Representa una caixa del joc amb un color assignat.
 */
public class Caixa {
    private ColorSokoban color;
    private boolean enfonsada;

    public Caixa(ColorSokoban nouColor) {
        color = nouColor;
        enfonsada = false;
    }

    public ColorSokoban getColor() {
        return color;
    }

    public boolean isEnfonsada() {
        return enfonsada;
    }
    
    public void enfonsar() {
        enfonsada = true;
    }
}