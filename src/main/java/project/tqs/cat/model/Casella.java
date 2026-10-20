package project.tqs.cat.model;

/**
 * Casella del tauler. Te un tipus (terra, paret, forat...).
 */
public class Casella {

    private TipusCasella tipus;

    public Casella(TipusCasella tipus) {
        this.tipus = tipus;
    }

    // El jugador no pot passar per parets ni per forats buits
    public boolean esTransitable() {
        if (tipus == TipusCasella.PARET || tipus == TipusCasella.FORAT_BUIT) {
            return false;
        }
        return true;
    }

    public TipusCasella getTipus() {
        return tipus;
    }
}