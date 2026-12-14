package com.domenkoder.twistyclock.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.domenkoder.twistyclock.model.Solve;

import java.util.ArrayList;
import java.util.List;

/**
 * Prikazovalnik grafa (Line Chart) za hitrosti/čase reševanja skozi čas.
 * Izdelan preko Canvas API brez zunanjih knjižnic.
 */
public class LineGraphView extends View {
    private List<Solve> solves = new ArrayList<>();
    private Paint linePaint;
    private Paint pointPaint;
    private Paint bestPointPaint;
    private Paint axisPaint;
    private Paint textPaint;
    private Path linePath;

    public LineGraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(0xFF6200EE); // Vijoličasta barva črte
        linePaint.setStrokeWidth(6f);
        linePaint.setStyle(Paint.Style.STROKE);

        pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pointPaint.setColor(0xFF3700B3);
        pointPaint.setStyle(Paint.Style.FILL);

        bestPointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bestPointPaint.setColor(0xFFFFD700); // Zlata barva za najboljši čas
        bestPointPaint.setStyle(Paint.Style.FILL);

        axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisPaint.setColor(0xFFCCCCCC);
        axisPaint.setStrokeWidth(2f);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(0xFF888888);
        textPaint.setTextSize(28f);

        linePath = new Path();
    }

    public void setSolves(List<Solve> solves) {
        this.solves = solves;
        invalidate(); // Osveži izris
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (solves == null || solves.isEmpty()) {
            canvas.drawText("Ni podatkov za graf", getWidth() / 2f - 120, getHeight() / 2f, textPaint);
            return;
        }

        long minTime = Long.MAX_VALUE;
        long maxTime = 0;
        int bestIndex = -1;

        List<Long> validTimes = new ArrayList<>();
        for (int i = 0; i < solves.size(); i++) {
            Solve s = solves.get(i);
            if (s.getPenalty() == Solve.Penalty.DNF) continue;
            long t = s.getEffectiveTimeMs();
            validTimes.add(t);
            if (t < minTime) {
                minTime = t;
                bestIndex = i;
            }
            if (t > maxTime) maxTime = t;
        }

        if (validTimes.isEmpty()) {
            canvas.drawText("Ni veljavnih časov za graf", getWidth() / 2f - 150, getHeight() / 2f, textPaint);
            return;
        }

        if (minTime == maxTime) {
            maxTime = minTime + 1000;
            minTime = Math.max(0, minTime - 1000);
        }

        float padding = 80f;
        float width = getWidth() - 2 * padding;
        float height = getHeight() - 2 * padding;

        // Izris osi
        canvas.drawLine(padding, padding, padding, getHeight() - padding, axisPaint);
        canvas.drawLine(padding, getHeight() - padding, getWidth() - padding, getHeight() - padding, axisPaint);

        // Oznake minimuma in maksimuma
        canvas.drawText(Solve.formatMs(maxTime), 10, padding + 10, textPaint);
        canvas.drawText(Solve.formatMs(minTime), 10, getHeight() - padding, textPaint);

        linePath.reset();
        int n = solves.size();
        float dx = n > 1 ? width / (n - 1) : width;

        List<Float> xCoords = new ArrayList<>();
        List<Float> yCoords = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            Solve s = solves.get(i);
            float x = padding + i * dx;
            float y;
            if (s.getPenalty() == Solve.Penalty.DNF) {
                y = padding;
            } else {
                long t = s.getEffectiveTimeMs();
                float ratio = (float) (t - minTime) / (maxTime - minTime);
                y = (getHeight() - padding) - ratio * height;
            }
            xCoords.add(x);
            yCoords.add(y);

            if (i == 0) {
                linePath.moveTo(x, y);
            } else {
                linePath.lineTo(x, y);
            }
        }

        canvas.drawPath(linePath, linePaint);

        // Izris točk
        for (int i = 0; i < n; i++) {
            Solve s = solves.get(i);
            if (s.getPenalty() == Solve.Penalty.DNF) continue;
            float x = xCoords.get(i);
            float y = yCoords.get(i);
            if (i == bestIndex) {
                canvas.drawCircle(x, y, 12f, bestPointPaint);
            } else {
                canvas.drawCircle(x, y, 7f, pointPaint);
            }
        }
    }
}
