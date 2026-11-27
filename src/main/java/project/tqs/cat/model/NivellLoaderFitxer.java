
package project.tqs.cat.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Implementacio real de NivellLoader que llegeix els nivells des de fitxers de text.
 * * Contracte de la classe:
 * - Invariant: directori != null && !directori.isBlank()
 */
public class NivellLoaderFitxer implements NivellLoader {

    private String directori;
    private Map<Integer, Posicio> posicionsJugador;
    private Map<Integer, Map<Posicio, Caixa>> caixesPerNivell;
    
    /**
     * Constructor de NivellLoaderFitxer.
     *
     * @pre nomDirectori != null && !nomDirectori.isBlank()
     * @post crea el carregador apuntant al directori indicat
     */

    public NivellLoaderFitxer(String nomDirectori) {
    	
    	if (nomDirectori == null || nomDirectori.isBlank()) {
            throw new IllegalArgumentException("El directori de nivells no pot ser nul ni buit");
        }
    	
        directori = nomDirectori;
        posicionsJugador = new HashMap<>();
        caixesPerNivell = new HashMap<>();
    }
    
    /**
     * Carrega el tauler del nivell indicat des del fitxer nivell<idNivell>.txt.
     *
     * @pre idNivell > 0
     * @post retorna el Tauler del nivell, o null si el fitxer no existeix
     */

    @Override
    public Tauler carregarNivell(int idNivell) {
    	if (idNivell <= 0) {
            throw new IllegalArgumentException("L'identificador del nivell ha de ser positiu");
        }

        Path ruta = Paths.get(directori, "nivell" + idNivell + ".txt");
        if (!Files.exists(ruta)) {
            return null;
        }
        List<String> linies;
        try {
            linies = Files.readAllLines(ruta);
        } catch (IOException e) {
            return null;
        }
        
        if (linies.isEmpty()) {
            throw new IllegalStateException("El fitxer del nivell " + idNivell + " esta buit");
        }

        int files = linies.size();
        int columnes = 0;
        for (int i = 0; i < files; i++) {
            int llargada = linies.get(i).length();
            if (llargada > columnes) {
                columnes = llargada;
            }
        }
        
        if (columnes == 0) {
            throw new IllegalStateException("El fitxer del nivell " + idNivell + " no te columnes");
        }

        Tauler tauler = new Tauler(files, columnes);
        Map<Posicio, Caixa> caixesNivell = new HashMap<>();
        posicionsJugador.remove(idNivell);
        
        for (int f = 0; f < files; f++) {
            String linia = linies.get(f);
            for (int c = 0; c < columnes; c++) {
                Posicio pos = new Posicio(f, c);
                if (c < linia.length()) {
                    char simbol = linia.charAt(c);
                    processarSimbol(simbol, pos, idNivell, tauler, caixesNivell);
                } else {
                    tauler.setCasella(pos, new Casella(TipusCasella.PARET));
                }
            }
        }
        
        if (!posicionsJugador.containsKey(idNivell)) {
            throw new IllegalStateException("El nivell " + idNivell + " no te posicio inicial del jugador");
        }
        
        caixesPerNivell.put(idNivell, caixesNivell);
        return tauler;
    }
    
    private void processarSimbol(char simbol, Posicio pos, int idNivell, Tauler tauler, Map<Posicio, 
    		Caixa> caixesNivell) {
        switch (simbol) {
            case '#':
                tauler.setCasella(pos, new Casella(TipusCasella.PARET));
                break;
            case '-':
            case ' ':
            	tauler.setCasella(pos, new Casella(TipusCasella.TERRA));
                break;
            case '$':
            	tauler.setCasella(pos, new Casella(TipusCasella.TERRA));
                caixesNivell.put(pos, new Caixa(ColorSokoban.CAP));
                break;
            case 'R':
            	tauler.setCasella(pos, new Casella(TipusCasella.TERRA));
                caixesNivell.put(pos, new Caixa(ColorSokoban.VERMELL));
                break;
            case 'B':
            	tauler.setCasella(pos, new Casella(TipusCasella.TERRA));
                caixesNivell.put(pos, new Caixa(ColorSokoban.BLAU));
                break;
            case 'G':
            	tauler.setCasella(pos, new Casella(TipusCasella.TERRA));
                caixesNivell.put(pos, new Caixa(ColorSokoban.VERD));
                break;
            case '@':
                tauler.setCasella(pos, new Casella(TipusCasella.TERRA));
                posicionsJugador.put(idNivell, pos);
                break;
            case '.':
                tauler.setCasella(pos, new Casella(TipusCasella.DESTI, ColorSokoban.CAP));
                break;
            case 'r':
                tauler.setCasella(pos, new Casella(TipusCasella.DESTI, ColorSokoban.VERMELL));
                break;
            case 'b':
                tauler.setCasella(pos, new Casella(TipusCasella.DESTI, ColorSokoban.BLAU));
                break;
            case 'g':
                tauler.setCasella(pos, new Casella(TipusCasella.DESTI, ColorSokoban.VERD));
                break;
            case 'O':
                tauler.setCasella(pos, new Casella(TipusCasella.FORAT_BUIT));
                break;
            default:
                break;
        }
    }
    
    public Posicio getPosicioJugador(int idNivell) {
        return posicionsJugador.get(idNivell);
    }

    public Map<Posicio, Caixa> getCaixes(int idNivell) {
    	return caixesPerNivell.get(idNivell);
    }
}