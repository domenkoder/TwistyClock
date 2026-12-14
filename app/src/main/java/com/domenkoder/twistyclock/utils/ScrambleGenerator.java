package com.domenkoder.twistyclock.utils;

import java.util.Random;

public class ScrambleGenerator {
    private static final String[] FACES = {"R", "L", "U", "D", "F", "B"};
    private static final String[] MODIFIERS = {"", "'", "2"};

    public static String generate3x3() {
        Random random = new Random();
        StringBuilder scramble = new StringBuilder();
        int lastFace = -1;
        int secondLastFace = -1;
        int length = 20;

        for (int i = 0; i < length; i++) {
            int face;
            do {
                face = random.nextInt(FACES.length);
            } while (face == lastFace || (face / 2 == lastFace / 2 && face == secondLastFace));

            secondLastFace = lastFace;
            lastFace = face;

            String move = FACES[face] + MODIFIERS[random.nextInt(MODIFIERS.length)];
            scramble.append(move).append(" ");
        }

        return scramble.toString().trim();
    }
}
