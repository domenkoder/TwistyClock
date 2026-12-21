package com.domenkoder.twistyclock.utils;

/**
 * Simulator stanja Rubikove kocke 3x3 za izračun barvnih ploskev (facelets) glede na premešalec (scramble).
 * Omogoča vizualni prikaz razporeda barv na vseh 6 straneh kocke (U, L, F, R, B, D) po navdihu Twisty Timerja.
 */
public class CubeSimulator {
    // Barve (indeksi 0-5): 0=Bela (U), 1=Rumena (D), 2=Zelena (F), 3=Modra (B), 4=Oranžna (L), 5=Rdeča (R)
    public static final int COLOR_WHITE = 0;
    public static final int COLOR_YELLOW = 1;
    public static final int COLOR_GREEN = 2;
    public static final int COLOR_BLUE = 3;
    public static final int COLOR_ORANGE = 4;
    public static final int COLOR_RED = 5;

    // 6 ploskev po 9 nalepk: 0=U, 1=L, 2=F, 3=R, 4=B, 5=D
    private final int[][] faces = new int[6][9];

    public CubeSimulator() {
        resetToSolved();
    }

    /**
     * Ponastavi kocko v rešeno stanje.
     */
    public void resetToSolved() {
        for (int i = 0; i < 9; i++) {
            faces[0][i] = COLOR_WHITE;  // U (Zgornja)
            faces[1][i] = COLOR_ORANGE; // L (Leva)
            faces[2][i] = COLOR_GREEN;  // F (Sprednja)
            faces[3][i] = COLOR_RED;    // R (Desna)
            faces[4][i] = COLOR_BLUE;   // B (Zadnja)
            faces[5][i] = COLOR_YELLOW; // D (Spodnja)
        }
    }

    public int[][] getFaces() {
        return faces;
    }

    /**
     * Aplucira celoten premešalec (scramble niz) na stanje kocke.
     */
    public void applyScramble(String scramble) {
        resetToSolved();
        if (scramble == null || scramble.isEmpty()) return;
        String[] moves = scramble.split("\\s+");
        for (String move : moves) {
            applyMove(move);
        }
    }

    private void applyMove(String move) {
        if (move.isEmpty()) return;
        char faceChar = move.charAt(0);
        boolean prime = move.contains("'");
        boolean doubleMove = move.contains("2");

        int times = 1;
        if (prime) times = 3;
        if (doubleMove) times = 2;

        for (int i = 0; i < times; i++) {
            switch (faceChar) {
                case 'R': rotateR(); break;
                case 'L': rotateL(); break;
                case 'U': rotateU(); break;
                case 'D': rotateD(); break;
                case 'F': rotateF(); break;
                case 'B': rotateB(); break;
            }
        }
    }

    private void rotateFaceClockwise(int f) {
        int[] temp = faces[f].clone();
        faces[f][0] = temp[6]; faces[f][1] = temp[3]; faces[f][2] = temp[0];
        faces[f][3] = temp[7]; faces[f][4] = temp[4]; faces[f][5] = temp[1];
        faces[f][6] = temp[8]; faces[f][7] = temp[5]; faces[f][8] = temp[2];
    }

    private void rotateU() {
        rotateFaceClockwise(0);
        int[] temp = {faces[1][0], faces[1][1], faces[1][2]};
        for (int i = 0; i < 3; i++) faces[1][i] = faces[2][i];
        for (int i = 0; i < 3; i++) faces[2][i] = faces[3][i];
        for (int i = 0; i < 3; i++) faces[3][i] = faces[4][i];
        for (int i = 0; i < 3; i++) faces[4][i] = temp[i];
    }

    private void rotateD() {
        rotateFaceClockwise(5);
        int[] temp = {faces[1][6], faces[1][7], faces[1][8]};
        for (int i = 6; i < 9; i++) faces[1][i] = faces[4][i];
        for (int i = 6; i < 9; i++) faces[4][i] = faces[3][i];
        for (int i = 6; i < 9; i++) faces[3][i] = faces[2][i];
        for (int i = 6; i < 9; i++) faces[2][i] = temp[i - 6];
    }

    private void rotateR() {
        rotateFaceClockwise(3);
        int[] temp = {faces[0][2], faces[0][5], faces[0][8]};
        faces[0][2] = faces[2][2]; faces[0][5] = faces[2][5]; faces[0][8] = faces[2][8];
        faces[2][2] = faces[5][2]; faces[2][5] = faces[5][5]; faces[2][8] = faces[5][8];
        faces[5][2] = faces[4][6]; faces[5][5] = faces[4][3]; faces[5][8] = faces[4][0];
        faces[4][6] = temp[0];     faces[4][3] = temp[1];     faces[4][0] = temp[2];
    }

    private void rotateL() {
        rotateFaceClockwise(1);
        int[] temp = {faces[0][0], faces[0][3], faces[0][6]};
        faces[0][0] = faces[4][8]; faces[0][3] = faces[4][5]; faces[0][6] = faces[4][2];
        faces[4][8] = faces[5][0]; faces[4][5] = faces[5][3]; faces[4][2] = faces[5][6];
        faces[5][0] = faces[2][0]; faces[5][3] = faces[2][3]; faces[5][6] = faces[2][6];
        faces[2][0] = temp[0];     faces[2][3] = temp[1];     faces[2][6] = temp[2];
    }

    private void rotateF() {
        rotateFaceClockwise(2);
        int[] temp = {faces[0][6], faces[0][7], faces[0][8]};
        faces[0][6] = faces[1][8]; faces[0][7] = faces[1][5]; faces[0][8] = faces[1][2];
        faces[1][2] = faces[5][0]; faces[1][5] = faces[5][1]; faces[1][8] = faces[5][2];
        faces[5][0] = faces[3][6]; faces[5][1] = faces[3][3]; faces[5][2] = faces[3][0];
        faces[3][0] = temp[0];     faces[3][3] = temp[1];     faces[3][6] = temp[2];
    }

    private void rotateB() {
        rotateFaceClockwise(4);
        int[] temp = {faces[0][0], faces[0][1], faces[0][2]};
        faces[0][0] = faces[3][2]; faces[0][1] = faces[3][5]; faces[0][2] = faces[3][8];
        faces[3][2] = faces[5][8]; faces[3][5] = faces[5][7]; faces[3][8] = faces[5][6];
        faces[5][6] = faces[1][0]; faces[5][7] = faces[1][3]; faces[5][8] = faces[1][6];
        faces[1][0] = temp[2];     faces[1][3] = temp[1];     faces[1][6] = temp[0];
    }
}
