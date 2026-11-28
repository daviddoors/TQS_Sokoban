package project.tqs.cat.controller;

import project.tqs.cat.model.JocSokoban;
import project.tqs.cat.view.VistaSokoban;
import project.tqs.cat.model.Direccio;

/**
 * Controlador principal del joc Sokoban.
 * Coordina la comunicacio entre el model (JocSokoban) i la vista (VistaSokoban).
 */

public class SokobanController {

    private JocSokoban model;
    private VistaSokoban vista;
    
    /**
     * Construeix el controlador amb el model i la vista indicats.
     *
     * @param jocModel instancia del model del joc
     * @param vistaSokoban instancia de la vista del joc
     */

    public SokobanController(JocSokoban jocModel, VistaSokoban vistaSokoban) {
    	if (jocModel == null || vistaSokoban == null) {
            throw new IllegalArgumentException("El model i la vista no poden ser nuls");
        }
        model = jocModel;
        vista = vistaSokoban;
    }

    /**
     * Inicia un nivell al model i actualitza la vista dibuixant el tauler inicial.
     *
     * @param idNivell identificador del nivell a carregar
     */
    public void iniciarJoc(int idNivell) {
        model.iniciarNivell(idNivell);
        vista.dibuixarTauler(model.getTauler(), model.getPosicioJugador(), model.getCaixes());
        vista.mostrarMissatge("Nivell " + idNivell + " - Fletxes: moure | Z: desfer | R: reiniciar");
    }
    
    /**
     * Processa una ordre de l'usuari i actualitza el model i la vista en consequencia.
     *
     * @param ordre comanda rebuda ("DESFER", "FINALITZAR", etc.)
     */
    public void processarOrdre(String ordre) {
    	if (ordre == null || ordre.isBlank()) {
            throw new IllegalArgumentException("L'ordre no pot ser nul·la o buida");
        }
    	if (esOrdreDireccio(ordre)) {
            processarMoviment(Direccio.valueOf(ordre));
    	}
    	else if ("DESFER".equals(ordre)) {
            boolean desfet = model.desferMoviment();
            if (desfet) {
            	vista.dibuixarTauler(model.getTauler(), model.getPosicioJugador(), model.getCaixes());
            } else {
                vista.mostrarMissatge("No hi ha cap moviment per desfer");
            }
        }
    	
    	else if ("REINICIAR".equals(ordre)) {
            iniciarJoc(model.getNivellActual());
        }
        
        else if ("FINALITZAR".equals(ordre)) {
            boolean desat = model.finalitzarPartida("Jugador1");
            if (desat) {
                vista.mostrarVictoria(model.getMoviments());
            } else {
                vista.mostrarMissatge("Error en desar la puntuacio");
            }
        }
        
        else {
            vista.mostrarMissatge("Ordre no reconeguda: " + ordre);
        }
    }
    
    private boolean esOrdreDireccio(String ordre) {
        return "AMUNT".equals(ordre)
                || "AVALL".equals(ordre)
                || "ESQUERRA".equals(ordre)
                || "DRETA".equals(ordre);
    }

    private void processarMoviment(Direccio direccio) {
        boolean mogut = model.moureJugador(direccio);
        if (mogut) {
            vista.dibuixarTauler(model.getTauler(), model.getPosicioJugador(), model.getCaixes());
            if (model.isNivellCompletat()) {
                boolean desat = model.finalitzarPartida("Jugador1");
                if (desat) {
                    vista.mostrarVictoria(model.getMoviments());
                }
                avancarSeguentNivell();
            }
        }
    }
    
    private void avancarSeguentNivell() {
        int seguentNivell = model.getNivellActual() + 1;
        try {
            iniciarJoc(seguentNivell);
        } catch (IllegalStateException e) {
        	vista.mostrarMissatge("Enhorabona! Has completat tots els 8 nivells!");
        }
    }
}