package project.tqs.cat.controller;

import project.tqs.cat.model.JocSokoban;
import project.tqs.cat.view.VistaSokoban;

public class SokobanController {

    private JocSokoban model;
    private VistaSokoban vista;

    public SokobanController(JocSokoban jocModel, VistaSokoban vistaSokoban) {
        model = jocModel;
        vista = vistaSokoban;
    }

    public void iniciarJoc(int idNivell) {
        model.iniciarNivell(idNivell);
        vista.dibuixarTauler(model.getTauler(), null, null);
    }
}