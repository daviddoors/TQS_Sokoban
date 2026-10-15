# Diagrama de Classes del Projecte Sokoban (TQS)

Aquest diagrama representa l'arquitectura Model-Vista-Controlador (MVC) i la integració dels 5 Mocks per a les proves del sistema.

```plantuml
@startuml
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle

' =========================
' MODEL
' =========================
package "project.tqs.cat.model" {

    enum TipusCasella {
        TERRA
        PARET
        FORAT_BUIT
        FORAT_OMPLERT
        DESTI
    }

    enum ColorSokoban {
        VERMELL
        BLAU
        VERD
        CAP
    }

    enum Direccio {
        AMUNT
        AVALL
        ESQUERRA
        DRETA
    }

    class Posicio {
        - fila: int
        - columna: int
        + Posicio(fila: int, columna: int)
        + getFila(): int
        + getColumna(): int
        + moure(dir: Direccio): Posicio
        + equals(obj: Object): boolean
    }

    class Caixa {
        - color: ColorSokoban
        - enfonsada: boolean
        + Caixa(color: ColorSokoban)
        + getColor(): ColorSokoban
        + isEnfonsada(): boolean
        + enfonsar(): void
    }

    class Casella {
        - tipus: TipusCasella
        - colorDesti: ColorSokoban
        + Casella(tipus: TipusCasella)
        + Casella(tipus: TipusCasella, color: ColorSokoban)
        + getTipus(): TipusCasella
        + getColorDesti(): ColorSokoban
        + omplirForat(): void
        + esTransitable(): boolean
    }

    class Tauler {
        - files: int
        - columnes: int
        - graella: Casella[][]
        + Tauler(files: int, columnes: int)
        + getFiles(): int
        + getColumnes(): int
        + esPosicioValida(fila: int, columna: int): boolean
        + getCasella(pos: Posicio): Casella
        + setCasella(pos: Posicio, casella: Casella): void
    }

    interface NivellLoader {
        + carregarNivell(idNivell: int): Tauler
    }

    interface AudioPlayer {
        + reproduirEfecte(nomEfecte: String): void
    }

    interface ScoreRepository {
        + desarPuntuacio(nivell: int, passos: int, jugador: String): boolean
    }

    interface HistorialMoviments {
        + registrarMoviment(dir: Direccio): void
        + desferUltimMoviment(): Direccio
        + getQuantitatPassos(): int
    }

    class JocSokoban {
        - moviments: int
        - partidaFinalitzada: boolean
        - posicioJugador: Posicio
        - caixes: Map<Posicio, Caixa>
        + JocSokoban(tauler: Tauler, loader: NivellLoader, audio: AudioPlayer, repo: ScoreRepository, historial: HistorialMoviments)
        + iniciarNivell(idNivell: int): void
        + moureJugador(dir: Direccio): boolean
        + comprovarVictoria(): boolean
        + getTauler(): Tauler
        + getMoviments(): int
        + isPartidaFinalitzada(): boolean
    }

    ' Relacions Model
    Tauler *-- Casella : conté
    Casella o-- TipusCasella : tipus
    Casella o-- ColorSokoban : destí
    Caixa o-- ColorSokoban : color
    JocSokoban o-- Tauler : administra
    JocSokoban o-- Posicio : jugador
    JocSokoban o-- Caixa : gestiona
    JocSokoban ..> Direccio : utilitza
    JocSokoban --> NivellLoader : utilitza (Mock 1: Manual)
    JocSokoban --> AudioPlayer : utilitza (Mock 2: Manual)
    JocSokoban --> ScoreRepository : utilitza (Mock 3: Mockito)
    JocSokoban --> HistorialMoviments : utilitza (Mock 4: Mockito)
}

' =========================
' VISTA
' =========================
package "project.tqs.cat.view" {
    interface VistaSokoban {
        + dibuixarTauler(tauler: Tauler, posJugador: Posicio, caixes: Map<Posicio, Caixa>): void
        + mostrarMissatge(missatge: String): void
        + mostrarVictoria(passos: int): void
    }
}

' =========================
' CONTROLADOR
' =========================
package "project.tqs.cat.controller" {
    class SokobanController {
        - model: JocSokoban
        - vista: VistaSokoban
        + SokobanController(model: JocSokoban, vista: VistaSokoban)
        + processarOrdre(ordre: String): void
        + iniciarJoc(idNivell: int): void
    }

    SokobanController --> JocSokoban : actualitza
    SokobanController --> VistaSokoban : notifica (Mock 5: Mockito)
}
@enduml
```