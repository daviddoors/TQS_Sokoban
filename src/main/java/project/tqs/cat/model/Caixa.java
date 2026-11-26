package project.tqs.cat.model;

/**
 * Representa una caixa del joc amb un color assignat.
 */
public class Caixa {
    private ColorSokoban color;

    public Caixa(ColorSokoban nouColor) {
        color = nouColor;
    }

    public ColorSokoban getColor() {
        return color;
    }

    public boolean isEnfonsada() {
        return false;
    }
}