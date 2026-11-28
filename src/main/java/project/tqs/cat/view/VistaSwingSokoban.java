package project.tqs.cat.view;

import java.util.HashMap;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import project.tqs.cat.model.Caixa;
import project.tqs.cat.model.Posicio;
import project.tqs.cat.model.Tauler;

/**
 * Implementacio grafica en Swing de la interficie VistaSokoban.
 */
public class VistaSwingSokoban extends JFrame implements VistaSokoban {

    private static final long serialVersionUID = 1L;
    private static final int AMPLADA_FINESTRA = 480;
    private static final int ALCADA_FINESTRA = 420;

    private Tauler taulerActual;
    private Posicio posicioJugadorActual;
    private Map<Posicio, Caixa> caixesActuals;
    private String ultimMissatge;
    private JLabel etiquetaEstat;

    /**
     * Crea la finestra Swing del joc Sokoban.
     *
     * @param visible true per mostrar la finestra, false per als tests
     */
    public VistaSwingSokoban(boolean visible) {
        super("Sokoban - TQS");
        caixesActuals = new HashMap<>();
        ultimMissatge = "";
        etiquetaEstat = new JLabel("", SwingConstants.CENTER);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(AMPLADA_FINESTRA, ALCADA_FINESTRA);
        add(etiquetaEstat);
        setVisible(visible);
    }

    @Override
    public void dibuixarTauler(Tauler tauler, Posicio posJugador, Map<Posicio, Caixa> caixes) {
        taulerActual = tauler;
        posicioJugadorActual = posJugador;
        if (caixes != null) {
            caixesActuals = new HashMap<>(caixes);
        } else {
            caixesActuals = new HashMap<>();
        }
        repaint();
    }

    @Override
    public void mostrarMissatge(String missatge) {
        ultimMissatge = missatge;
        etiquetaEstat.setText(missatge);
    }

    @Override
    public void mostrarVictoria(int passos) {
        ultimMissatge = "Nivell completat en " + passos + " passos!";
        etiquetaEstat.setText(ultimMissatge);
    }

    public Tauler getTaulerActual() {
        return taulerActual;
    }

    public Posicio getPosicioJugadorActual() {
        return posicioJugadorActual;
    }

    public Map<Posicio, Caixa> getCaixesActuals() {
        return caixesActuals;
    }

    public String getUltimMissatge() {
        return ultimMissatge;
    }
}