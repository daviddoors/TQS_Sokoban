package project.tqs.cat.model;

/**
 * Casella del tauler. Te un tipus (terra, paret, forat...) i, si es un desti,
 * un color.
 *
 * Contracte:
 * - Invariant: el tipus i el color mai son null
 * - Invariant: si no es DESTI, el color es CAP
 */
public class Casella {

    private TipusCasella tipus;
    private ColorSokoban color;

    // Constructor per a caselles sense color
    // pre: tipus != null
    public Casella(TipusCasella tipus) {
        this(tipus, ColorSokoban.CAP);
    }

    // Constructor amb color (nomes per a destins)
    // pre: tipus != null i color != null
    // pre: si el tipus no es DESTI, el color ha de ser CAP
    public Casella(TipusCasella tipus, ColorSokoban color) {
        if (tipus == null || color == null) {
            throw new IllegalArgumentException("Tipus o color null");
        }
        if (tipus != TipusCasella.DESTI && color != ColorSokoban.CAP) {
            throw new IllegalArgumentException("Nomes els destins poden tenir color");
        }
        this.tipus = tipus;
        this.color = color;
    }

    public TipusCasella getTipus() {
        return tipus;
    }

    public ColorSokoban getColorDesti() {
        return color;
    }

    // El jugador no pot passar per parets ni per forats buits
    public boolean esTransitable() {
        if (tipus == TipusCasella.PARET || tipus == TipusCasella.FORAT_BUIT) {
            return false;
        }
        return true;
    }

    // Quan una caixa cau en un forat, el forat queda tapat
    // pre: la casella ha de ser FORAT_BUIT
    // post: la casella passa a FORAT_OMPLERT
    public void omplirForat() {
        if (tipus != TipusCasella.FORAT_BUIT) {
            throw new IllegalStateException("Aquesta casella no es un forat buit");
        }
        tipus = TipusCasella.FORAT_OMPLERT;
    }
}