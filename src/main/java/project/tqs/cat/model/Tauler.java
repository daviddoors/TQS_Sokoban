package project.tqs.cat.model;

public class Tauler {

    private int files;
    private int columnes;

    public Tauler(int numFiles, int numColumnes) {
        files = numFiles;
        columnes = numColumnes;
    }

    public int getFiles() {
        return files;
    }

    public int getColumnes() {
        return columnes;
    }
}