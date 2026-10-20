package project.tqs.cat.model;

/**
 * Tipus de terreny que pot tenir cada casella del tauler.
 * - TERRA: terra normal, transitable.
 * - PARET: obstacle, no transitable.
 * - FORAT_BUIT: forat sense omplir; el jugador no hi pot entrar,
 *   pero si hi empeny una caixa, el forat queda omplert.
 * - FORAT_OMPLERT: forat tapat per una caixa, ja transitable.
 * - DESTI: casella on s'han de col·locar les caixes (pot tenir color).
 */
public enum TipusCasella {
    TERRA,
    PARET,
    FORAT_BUIT,
    FORAT_OMPLERT,
    DESTI
}