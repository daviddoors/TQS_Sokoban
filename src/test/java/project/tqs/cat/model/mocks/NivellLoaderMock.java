package project.tqs.cat.model.mocks;

import java.util.HashMap;
import java.util.Map;

import project.tqs.cat.model.NivellLoader;
import project.tqs.cat.model.Tauler;

/**
 * Mock object manual de NivellLoader.
 * Substitueix la lectura de fitxers de nivell: el test indica quin Tauler
 * ha de retornar cada id de nivell. Si l'id no s'ha configurat, retorna null
 * (simula un nivell inexistent). Tambe compta quantes vegades s'ha cridat.
 */
public class NivellLoaderMock implements NivellLoader {

    private Map<Integer, Tauler> nivells = new HashMap<>();
    private int crides = 0;
    private int ultimIdDemanat = -1;

    /** Configura el tauler que es retornara per a l'id indicat. */
    public void afegirNivell(int idNivell, Tauler tauler) {
        nivells.put(idNivell, tauler);
    }

    @Override
    public Tauler carregarNivell(int idNivell) {
        crides++;
        ultimIdDemanat = idNivell;
        return nivells.get(idNivell);
    }

    public int getCrides() {
        return crides;
    }

    public int getUltimIdDemanat() {
        return ultimIdDemanat;
    }
}
