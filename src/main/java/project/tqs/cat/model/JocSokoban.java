package project.tqs.cat.model;

/**
 * Classe principal del Model: controla l'estat d'una partida de Sokoban.
 * Rep les dependencies externes (carrega de nivells, audio, puntuacions i
 * historial) pel constructor perque als tests es puguin substituir per mocks.
 */
public class JocSokoban {

    private NivellLoader loader;
    private AudioPlayer audio;
    private ScoreRepository repo;
    private HistorialMoviments historial;

    private Tauler tauler;
    private int nivellActual;

    public JocSokoban(NivellLoader nivellLoader, AudioPlayer audioPlayer,
                      ScoreRepository scoreRepository, HistorialMoviments historialMoviments) {
        loader = nivellLoader;
        audio = audioPlayer;
        repo = scoreRepository;
        historial = historialMoviments;
    }

    /**
     * Carrega el nivell indicat i el deixa preparat per jugar.
     * Versio 1.
     *
     * @param idNivell identificador del nivell
     */
    public void iniciarNivell(int idNivell) {
        tauler = loader.carregarNivell(idNivell);
        nivellActual = idNivell;
        audio.reproduirEfecte("inici_nivell");
    }

    public Tauler getTauler() {
        return tauler;
    }

    public int getNivellActual() {
        return nivellActual;
    }
}
