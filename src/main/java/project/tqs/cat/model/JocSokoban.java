package project.tqs.cat.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Classe principal del Model: controla l'estat d'una partida de Sokoban.
 * Rep les dependencies externes (carrega de nivells, audio, puntuacions i
 * historial) pel constructor perque als tests es puguin substituir per mocks.
 *
 * Contracte:
 * - Invariant: loader, audio, repo i historial mai son null
 * - Invariant: si getTauler() != null, getNivellActual() > 0
 */
public class JocSokoban {

    private NivellLoader loader;
    private AudioPlayer audio;
    private ScoreRepository repo;
    private HistorialMoviments historial;
    private Posicio posicioJugador;

    private Tauler tauler;
    private int nivellActual;
    private boolean partidaFinalitzada;
    private Map<Posicio, Caixa> caixes;
    private Deque<EstatPas> pilaEstats;


    /**
     * Crea un joc amb les seves dependencies.
     *
     * @pre cap parametre es null (si no, IllegalArgumentException)
     */
    public JocSokoban(NivellLoader nivellLoader, AudioPlayer audioPlayer,
                      ScoreRepository scoreRepository, HistorialMoviments historialMoviments) {
        if (nivellLoader == null || audioPlayer == null || scoreRepository == null || historialMoviments == null) {
            throw new IllegalArgumentException("Les dependencies del joc no poden ser nul·les");
        }
        loader = nivellLoader;
        audio = audioPlayer;
        repo = scoreRepository;
        pilaEstats = new ArrayDeque<>();
        historial = historialMoviments;
        caixes = new HashMap<>();
    }

    /**
     * Carrega el nivell indicat i el deixa preparat per jugar.
     * Versio 2: es comproven les precondicions i que el nivell existeixi.
     *
     * @param idNivell identificador del nivell
     * @pre idNivell > 0 (si no, IllegalArgumentException)
     * @pre el nivell existeix (si el loader retorna null, IllegalStateException)
     * @post getTauler() es el tauler del nivell i getNivellActual() == idNivell
     */
    public void iniciarNivell(int idNivell) {
        if (idNivell <= 0) {
            throw new IllegalArgumentException("L'identificador de nivell ha de ser positiu");
        }
        Tauler nouTauler = loader.carregarNivell(idNivell);
        if (nouTauler == null) {
            throw new IllegalStateException("El nivell " + idNivell + " no existeix");
        }
        tauler = nouTauler;
        nivellActual = idNivell;
        partidaFinalitzada = false;
        posicioJugador = loader.getPosicioJugador(idNivell);
        Map<Posicio, Caixa> caixesCarregades = loader.getCaixes(idNivell);
        if (caixesCarregades != null) {
            caixes = new HashMap<>(caixesCarregades);
        } else {
            caixes = new HashMap<>();
        }
        pilaEstats.clear();
        audio.reproduirEfecte("inici_nivell");
    }
    
    public Tauler getTauler() {
        return tauler;
    }

    public int getNivellActual() {
        return nivellActual;
    }

    /**
     * Desfa l'ultim moviment de la partida.
     * Versio 2: es comprova que hi hagi un nivell en joc.
     *
     * @return true si s'ha desfet un moviment, false si l'historial era buit
     * @pre getTauler() != null (si no, IllegalStateException)
     */
    public boolean desferMoviment() {
        comprovarNivellIniciat();
        Direccio ultim = historial.desferUltimMoviment();
        if (ultim == null) {
            return false;
        }
        if (!pilaEstats.isEmpty()) {
            EstatPas pas = pilaEstats.pop();
            posicioJugador = pas.posJugadorAnterior;
            if (pas.caixaMoguda != null) {
                if (pas.foratOmplert) {
                    tauler.setCasella(pas.posCaixaNova, new Casella(TipusCasella.FORAT_BUIT));
                } else {
                    caixes.remove(pas.posCaixaNova);
                }
                caixes.put(pas.posCaixaAnterior, pas.caixaMoguda);
            }
        }
        audio.reproduirEfecte("desfer");
        return true;
    }

    /** @return nombre de moviments fets a la partida actual */
    public int getMoviments() {
        return historial.getQuantitatPassos();
    }

    /**
     * Acaba la partida i desa la puntuacio del jugador.
     * Versio 2: precondicions i tractament de l'error en desar.
     *
     * @param jugador nom del jugador
     * @return true si la puntuacio s'ha desat, false si el repositori ha fallat
     * @pre hi ha un nivell iniciat i la partida no esta finalitzada (si no, IllegalStateException)
     * @pre jugador != null i no buit (si no, IllegalArgumentException)
     * @post isPartidaFinalitzada() == true
     */
    public boolean finalitzarPartida(String jugador) {
        comprovarNivellIniciat();
        if (partidaFinalitzada) {
            throw new IllegalStateException("La partida ja esta finalitzada");
        }
        if (jugador == null || jugador.isBlank()) {
            throw new IllegalArgumentException("El nom del jugador no pot ser buit");
        }

        boolean desada = repo.desarPuntuacio(nivellActual, getMoviments(), jugador);
        partidaFinalitzada = true;
        if (desada) {
            audio.reproduirEfecte("victoria");
        } else {
            audio.reproduirEfecte("error_desar");
        }
        return desada;
    }

    public boolean isPartidaFinalitzada() {
        return partidaFinalitzada;
    }

    /** Precondicio comuna: hi ha d'haver un nivell carregat. */
    private void comprovarNivellIniciat() {
        if (tauler == null) {
            throw new IllegalStateException("No hi ha cap nivell iniciat");
        }
    }
    
    public Posicio getPosicioJugador() {
        return posicioJugador;
    }
    
    public Map<Posicio, Caixa> getCaixes() {
        return caixes;
    }

    /**
     * Mou el jugador en la direccio indicada si la casella es transitable.
     *
     * @param dir direccio del moviment
     * @return true si el moviment s'ha pogut realitzar
     */
    public boolean moureJugador(Direccio dir) {
        comprovarNivellIniciat();
        Posicio desti = posicioVeina(posicioJugador, dir);
        if (desti == null) {
            return false;
        }
        if (!tauler.getCasella(desti).esTransitable()) {
            return false;
        }
        
        Caixa caixaMoguda = null;
        Posicio destiCaixa = null;
        boolean foratOmplert = false;
        
        if (caixes.containsKey(desti)) {
            destiCaixa = desti.moure(dir);
            if (!tauler.esPosicioValida(destiCaixa.getFila(), destiCaixa.getColumna())) {
                return false;
            }
            Casella casellaDestiCaixa = tauler.getCasella(destiCaixa);
            if (casellaDestiCaixa.getTipus() == TipusCasella.FORAT_BUIT) {
            	caixaMoguda = caixes.remove(desti);
                tauler.setCasella(destiCaixa, new Casella(TipusCasella.FORAT_OMPLERT));
                foratOmplert = true;
            } else {
                if (!casellaDestiCaixa.esTransitable() || caixes.containsKey(destiCaixa)) {
                    return false;
                }
                caixaMoguda = caixes.remove(desti);
                caixes.put(destiCaixa, caixaMoguda);
            }
        }
        pilaEstats.push(new EstatPas(posicioJugador, desti, caixaMoguda, destiCaixa, foratOmplert));
        posicioJugador = desti;
        historial.registrarMoviment(dir);
        return true;
    }
    
    /**
     * Calcula la posicio veina en la direccio indicada sense crear mai una
     * Posicio amb coordenades negatives (Posicio.moure llançaria excepcio).
     *
     * @return la posicio veina, o null si queda fora del tauler
     */
    private Posicio posicioVeina(Posicio origen, Direccio dir) {
        int fila = origen.getFila();
        int columna = origen.getColumna();
        if (dir == Direccio.AMUNT) {
            fila--;
        }
        if (dir == Direccio.AVALL) {
            fila++;
        }
        if (dir == Direccio.ESQUERRA) {
            columna--;
        }
        if (dir == Direccio.DRETA) {
            columna++;
        }
        if (!tauler.esPosicioValida(fila, columna)) {
            return null;
        }
        return new Posicio(fila, columna);
    }

    /**
     * Comprova si totes les caixes del nivell estan situades sobre un desti
     * del seu mateix color.
     *
     * @return true si el nivell esta completat
     */
    public boolean isNivellCompletat() {
        comprovarNivellIniciat();
        if (caixes.isEmpty()) {
            return false;
        }
        for (Map.Entry<Posicio, Caixa> entrada : caixes.entrySet()) {
            Casella casella = tauler.getCasella(entrada.getKey());
            if (casella.getTipus() != TipusCasella.DESTI) {
                return false;
            }
            ColorSokoban colorCaixa = entrada.getValue().getColor();
            ColorSokoban colorDesti = casella.getColorDesti();
            if (colorCaixa != ColorSokoban.CAP
                    && colorDesti != ColorSokoban.CAP
                    && colorCaixa != colorDesti) {
                return false;
            }
        }
        return true;
    }
    
    private static class EstatPas {
        private Posicio posJugadorAnterior;
        private Posicio posCaixaAnterior;
        private Caixa caixaMoguda;
        private Posicio posCaixaNova;
        private boolean foratOmplert;

        EstatPas(Posicio jugAnt, Posicio caixaAnt, Caixa caixa, Posicio caixaNova, boolean forat) {
            posJugadorAnterior = jugAnt;
            posCaixaAnterior = caixaAnt;
            caixaMoguda = caixa;
            posCaixaNova = caixaNova;
            foratOmplert = forat;
        }
    }
    
    
}
