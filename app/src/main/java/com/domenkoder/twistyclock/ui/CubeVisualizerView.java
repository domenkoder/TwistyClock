package com.domenkoder.twistyclock.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.domenkoder.twistyclock.utils.CubeSimulator;

/**
 * Vizualni prikaz barvnih ploskev Rubikove kocke (2D net izris prek Canvas API),
 * ki vizualno prikaže premešano kocko na vseh straneh po navdihu Twisty Timerja.
 */
public class CubeVisualizerView extends View {
    private final CubeSimulator cubeSimulator = new CubeSimulator();
    private final Paint stickerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // Barve nalepk ploskev kocke
    private final int[] colors = {
        0xFFFFFFFF, // Bela (U - Zgornja)
        0xFFFFD700, // Rumena (D - Spodnja)
        0xFF00C853, // Zelena (F - Sprednja)
        0xFF2962FF, // Modra (B - Zadnja)
        0xFFFF6D00, // Oranžna (L - Leva)
        0xFFD50000  // Rdeča (R - Desna)
    };

    public CubeVisualizerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(2f);
        borderPaint.setColor(0xFF222222);
    }

    /**
     * Nastavi premešalec in izračuna stanje ploskev kocke.
     */
    public void setScramble(String scramble) {
        cubeSimulator.applyScramble(scramble);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int[][] faces = cubeSimulator.getFaces();

        float minDim = Math.min(getWidth(), getHeight());
        if (minDim <= 0) return;

        // Mreža: 12 stolpcev, 9 vrstic za 2D križ ploskev (U, L, F, R, B, D)
        float cellSize = minDim / 12f;

        drawFace(canvas, faces[0], 3 * cellSize, 0 * cellSize, cellSize); // U (Zgornja)
        drawFace(canvas, faces[1], 0 * cellSize, 3 * cellSize, cellSize); // L (Leva)
        drawFace(canvas, faces[2], 3 * cellSize, 3 * cellSize, cellSize); // F (Sprednja)
        drawFace(canvas, faces[3], 6 * cellSize, 3 * cellSize, cellSize); // R (Desna)
        drawFace(canvas, faces[4], 9 * cellSize, 3 * cellSize, cellSize); // B (Zadnja)
        drawFace(canvas, faces[5], 3 * cellSize, 6 * cellSize, cellSize); // D (Spodnja)
    }

    private void drawFace(Canvas canvas, int[] face, float startX, float startY, float cellSize) {
        float padding = 2f;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int colorIndex = face[row * 3 + col];
                stickerPaint.setColor(colors[colorIndex]);

                float left = startX + col * cellSize + padding;
                float top = startY + row * cellSize + padding;
                float right = startX + (col + 1) * cellSize - padding;
                float bottom = startY + (row + 1) * cellSize - padding;

                RectF rect = new RectF(left, top, right, bottom);
                canvas.drawRoundRect(rect, 4f, 4f, stickerPaint);
                canvas.drawRoundRect(rect, 4f, 4f, borderPaint);
            }
        }
    }
}
