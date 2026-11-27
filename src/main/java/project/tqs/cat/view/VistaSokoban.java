package project.tqs.cat.view;

import java.util.Map;

import project.tqs.cat.model.Caixa;
import project.tqs.cat.model.Posicio;
import project.tqs.cat.model.Tauler;

public interface VistaSokoban {

    void dibuixarTauler(Tauler tauler, Posicio posJugador, Map<Posicio, Caixa> caixes);
    
    void mostrarMissatge(String missatge);

    void mostrarVictoria(int passos);
}