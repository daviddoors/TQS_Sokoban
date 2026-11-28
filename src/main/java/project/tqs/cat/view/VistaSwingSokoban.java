package project.tqs.cat.view;

import java.util.HashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import project.tqs.cat.controller.SokobanController;
import project.tqs.cat.model.ColorSokoban;
import project.tqs.cat.model.Caixa;
import project.tqs.cat.model.Casella;
import project.tqs.cat.model.Posicio;
import project.tqs.cat.model.Tauler;
import project.tqs.cat.model.TipusCasella;

/**
 * Implementacio grafica en Swing de la interficie VistaSokoban.
 */
public class VistaSwingSokoban extends JFrame implements VistaSokoban {

    private static final long serialVersionUID = 1L;
    private static final int AMPLADA_FINESTRA = 480;
    private static final int ALCADA_FINESTRA = 420;
    private static final int MIDA_CASELLA = 56;

    private Tauler taulerActual;
    private Posicio posicioJugadorActual;
    private Map<Posicio, Caixa> caixesActuals;
    private String ultimMissatge;
    private JLabel etiquetaEstat;
    private SokobanController controlador;
    private PanellTauler panellTauler;

    /**
     * Crea la finestra Swing del joc Sokoban.
     *
     * @param visible true per mostrar la finestra, false per als tests
     */
    public VistaSwingSokoban(boolean visible) {
    	super("Sokoban - TQS");
        caixesActuals = new HashMap<>();
        ultimMissatge = "Usa les fletxes per moure't";
        setLayout(new BorderLayout());
        etiquetaEstat = new JLabel(ultimMissatge, SwingConstants.CENTER);
        etiquetaEstat.setFont(new Font("SansSerif", Font.BOLD, 14));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(AMPLADA_FINESTRA, ALCADA_FINESTRA);
        add(etiquetaEstat, BorderLayout.NORTH);

        panellTauler = new PanellTauler();
        add(panellTauler, BorderLayout.CENTER);

        JPanel panellBotons = new JPanel();
        JButton botoDesfer = new JButton("Desfer (Z)");
        botoDesfer.setFocusable(false);
        botoDesfer.addActionListener(e -> gestionarTecla(KeyEvent.VK_Z));
        panellBotons.add(botoDesfer);
        JButton botoReiniciar = new JButton("Reiniciar (R)");
        botoReiniciar.setFocusable(false);
        botoReiniciar.addActionListener(e -> gestionarTecla(KeyEvent.VK_R));
        panellBotons.add(botoReiniciar);
        add(panellBotons, BorderLayout.SOUTH);
        
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                gestionarTecla(e.getKeyCode());
            }
        });
        setFocusable(true);
        setLocationRelativeTo(null);
        setVisible(visible);
    }
    
    public void setControlador(SokobanController nouControlador) {
        controlador = nouControlador;
    }

    public void gestionarTecla(int codiTecla) {
        if (controlador == null) {
            return;
        }
        if (codiTecla == KeyEvent.VK_UP || codiTecla == KeyEvent.VK_W) {
            controlador.processarOrdre("AMUNT");
        } else if (codiTecla == KeyEvent.VK_DOWN || codiTecla == KeyEvent.VK_S) {
            controlador.processarOrdre("AVALL");
        } else if (codiTecla == KeyEvent.VK_LEFT || codiTecla == KeyEvent.VK_A) {
            controlador.processarOrdre("ESQUERRA");
        } else if (codiTecla == KeyEvent.VK_RIGHT || codiTecla == KeyEvent.VK_D) {
            controlador.processarOrdre("DRETA");
        } else if (codiTecla == KeyEvent.VK_Z) {
            controlador.processarOrdre("DESFER");
        }
        else if (codiTecla == KeyEvent.VK_R) {
            controlador.processarOrdre("REINICIAR");
        }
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
        
        if (taulerActual != null) {
            int amplada = taulerActual.getColumnes() * MIDA_CASELLA;
            int alcada = taulerActual.getFiles() * MIDA_CASELLA;
            panellTauler.setPreferredSize(new Dimension(amplada, alcada));
            pack();
        }
        panellTauler.repaint();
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
    
    private class PanellTauler extends JPanel {

        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (taulerActual == null) {
                return;
            }
            for (int f = 0; f < taulerActual.getFiles(); f++) {
                for (int c = 0; c < taulerActual.getColumnes(); c++) {
                    dibuixarCasella(g, f, c);
                }
            }
        }

        private void dibuixarCasella(Graphics g, int fila, int columna) {
            int x = columna * MIDA_CASELLA;
            int y = fila * MIDA_CASELLA;
            Posicio pos = new Posicio(fila, columna);
            Casella casella = taulerActual.getCasella(pos);

            if (casella.getTipus() == TipusCasella.PARET) {
                g.setColor(new Color(60, 63, 65));
                g.fillRect(x, y, MIDA_CASELLA, MIDA_CASELLA);
            } else if (casella.getTipus() == TipusCasella.FORAT_BUIT) {
                g.setColor(Color.BLACK);
                g.fillRect(x, y, MIDA_CASELLA, MIDA_CASELLA);
            } 
            
            else if (casella.getTipus() == TipusCasella.FORAT_OMPLERT) {
                g.setColor(new Color(165, 130, 95));
                g.fillRect(x, y, MIDA_CASELLA, MIDA_CASELLA);
            }
            
            else {
                g.setColor(new Color(235, 235, 235));
                g.fillRect(x, y, MIDA_CASELLA, MIDA_CASELLA);
            }

            g.setColor(Color.LIGHT_GRAY);
            g.drawRect(x, y, MIDA_CASELLA, MIDA_CASELLA);

            if (casella.getTipus() == TipusCasella.DESTI) {
                g.setColor(obtenirColorAwt(casella.getColorDesti(), new Color(100, 180, 100)));
                int marge = MIDA_CASELLA / 4;
                g.fillOval(x + marge, y + marge, MIDA_CASELLA / 2, MIDA_CASELLA / 2);
            }

            if (caixesActuals.containsKey(pos)) {
                Caixa caixa = caixesActuals.get(pos);
                g.setColor(obtenirColorAwt(caixa.getColor(), new Color(210, 140, 60)));
                g.fillRect(x + 6, y + 6, MIDA_CASELLA - 12, MIDA_CASELLA - 12);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x + 6, y + 6, MIDA_CASELLA - 12, MIDA_CASELLA - 12);
            }

            if (pos.equals(posicioJugadorActual)) {
                g.setColor(new Color(40, 110, 220));
                g.fillOval(x + 10, y + 10, MIDA_CASELLA - 20, MIDA_CASELLA - 20);
            }
        }

        private Color obtenirColorAwt(ColorSokoban colorSokoban, Color defecte) {
            if (colorSokoban == ColorSokoban.VERMELL) {
                return new Color(220, 60, 60);
            } else if (colorSokoban == ColorSokoban.BLAU) {
                return new Color(60, 120, 220);
            } else if (colorSokoban == ColorSokoban.VERD) {
                return new Color(60, 180, 90);
            }
            return defecte;
        }
    }
}