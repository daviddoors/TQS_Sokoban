package project.tqs.cat;

import java.awt.Toolkit;
import java.util.ArrayDeque;
import java.util.Deque;

import javax.swing.SwingUtilities;

import project.tqs.cat.controller.SokobanController;
import project.tqs.cat.model.AudioPlayer;
import project.tqs.cat.model.Direccio;
import project.tqs.cat.model.HistorialMoviments;
import project.tqs.cat.model.JocSokoban;
import project.tqs.cat.model.NivellLoader;
import project.tqs.cat.model.NivellLoaderFitxer;
import project.tqs.cat.model.ScoreRepository;
import project.tqs.cat.view.VistaSwingSokoban;

/**
 * Punt d'entrada de l'aplicacio grafica Sokoban.
 */
public final class Main {

    private static final String RUTA_NIVELLS = "src/main/resources/nivells";
    private static final int NIVELL_INICIAL = 1;

    private Main() {
    }

    /**
     * Inicia la interficie grafica del joc Sokoban.
     *
     * @param args arguments de linia de comandes
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> arrencarJoc());
    }

    private static void arrencarJoc() {
        NivellLoader loader = new NivellLoaderFitxer(RUTA_NIVELLS);
        AudioPlayer audio = new AudioPlayerSistema();
        ScoreRepository repo = new ScoreRepositoryConsola();
        HistorialMoviments historial = new HistorialMovimentsPila();

        JocSokoban model = new JocSokoban(loader, audio, repo, historial);
        VistaSwingSokoban vista = new VistaSwingSokoban(true);
        SokobanController controlador = new SokobanController(model, vista);

        vista.setControlador(controlador);
        controlador.iniciarJoc(NIVELL_INICIAL);
        vista.requestFocusInWindow();
    }

    private static class AudioPlayerSistema implements AudioPlayer {
        @Override
        public void reproduirEfecte(String nomEfecte) {
            if ("victoria".equals(nomEfecte)) {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    }

    private static class ScoreRepositoryConsola implements ScoreRepository {
        @Override
        public boolean desarPuntuacio(int nivell, int passos, String jugador) {
            System.out.println("Puntuacio desada -> Jugador: " + jugador
                    + " | Nivell: " + nivell + " | Passos: " + passos);
            return true;
        }
    }

    private static class HistorialMovimentsPila implements HistorialMoviments {
        private Deque<Direccio> passos = new ArrayDeque<>();

        @Override
        public void registrarMoviment(Direccio direccio) {
            passos.push(direccio);
        }

        @Override
        public Direccio desferUltimMoviment() {
            if (passos.isEmpty()) {
                return null;
            }
            return passos.pop();
        }

        @Override
        public int getQuantitatPassos() {
            return passos.size();
        }
    }
}