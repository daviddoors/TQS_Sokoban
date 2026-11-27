package project.tqs.cat.controller;

import project.tqs.cat.model.JocSokoban;
import project.tqs.cat.view.VistaSokoban;

public class SokobanController {

    private JocSokoban model;
    private VistaSokoban vista;

    public SokobanController(JocSokoban jocModel, VistaSokoban vistaSokoban) {
    	if (jocModel == null || vistaSokoban == null) {
            throw new IllegalArgumentException("El model i la vista no poden ser nuls");
        }
        model = jocModel;
        vista = vistaSokoban;
    }

    public void iniciarJoc(int idNivell) {
        model.iniciarNivell(idNivell);
        vista.dibuixarTauler(model.getTauler(), null, null);
    }
    
    public void processarOrdre(String ordre) {
    	if (ordre == null || ordre.isBlank()) {
            throw new IllegalArgumentException("L'ordre no pot ser nul·la o buida");
        }
        if ("DESFER".equals(ordre)) {
            boolean desfet = model.desferMoviment();
            if (desfet) {
                vista.dibuixarTauler(model.getTauler(), null, null);
            } else {
                vista.mostrarMissatge("No hi ha cap moviment per desfer");
            }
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
}