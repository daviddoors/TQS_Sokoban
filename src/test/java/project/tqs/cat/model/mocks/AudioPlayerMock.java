package project.tqs.cat.model.mocks;

import java.util.ArrayList;
import java.util.List;

import project.tqs.cat.model.AudioPlayer;

/**
 * Mock object manual d'AudioPlayer.
 * No reprodueix cap so: nomes guarda en ordre els noms dels efectes
 * demanats perque el test pugui comprovar quins sons ha llançat el model.
 */
public class AudioPlayerMock implements AudioPlayer {

    private List<String> efectes = new ArrayList<>();

    @Override
    public void reproduirEfecte(String nomEfecte) {
        efectes.add(nomEfecte);
    }

    /** @return llista dels efectes reproduits, en ordre */
    public List<String> getEfectes() {
        return efectes;
    }

    /** @return l'ultim efecte reproduit, o null si no se n'ha reproduit cap */
    public String getUltimEfecte() {
        if (efectes.isEmpty()) {
            return null;
        }
        return efectes.get(efectes.size() - 1);
    }
}
