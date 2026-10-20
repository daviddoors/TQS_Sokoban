package project.tqs.cat.model;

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

    private Tauler tauler;
    private int nivellActual;
    private boolean partidaFinalitzada;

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
        historial = historialMoviments;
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
        audio.reproduirEfecte("desfer");
        return true;
    }

    /** @return nombre de moviments fets a la partida actual */
    public int getMoviments() {
        return historial.getQuantitatPassos();
    }

    /**
     * Acaba la partida i desa la puntuacio del jugador.
     * Versio 1.
     *
     * @param jugador nom del jugador
     * @return el resultat de desar la puntuacio
     */
    public boolean finalitzarPartida(String jugador) {
        boolean desada = repo.desarPuntuacio(nivellActual, getMoviments(), jugador);
        partidaFinalitzada = true;
        audio.reproduirEfecte("victoria");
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
}
