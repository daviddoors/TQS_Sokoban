
package project.tqs.cat.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Implementacio real de NivellLoader que llegeix els nivells des de fitxers de text.
 */
public class NivellLoaderFitxer implements NivellLoader {

    private String directori;

    public NivellLoaderFitxer(String nomDirectori) {
        directori = nomDirectori;
    }

    @Override
    public Tauler carregarNivell(int idNivell) {
        Path ruta = Paths.get(directori, "nivell" + idNivell + ".txt");
        List<String> linies;
        try {
            linies = Files.readAllLines(ruta);
        } catch (IOException e) {
            return null;
        }

        int files = linies.size();
        int columnes = 0;
        for (int i = 0; i < files; i++) {
            int llargada = linies.get(i).length();
            if (llargada > columnes) {
                columnes = llargada;
            }
        }

        Tauler tauler = new Tauler(files, columnes);
        return tauler;
    }
}