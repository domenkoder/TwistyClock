package com.domenkoder.twistyclock.utils;

import com.domenkoder.twistyclock.model.Solve;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Pomožni razred za izračun statistik reševanja Rubikove kocke (povprečja, ao5, ao12, ao50, ao10, standardni odklon, najboljši časi).
 */
public class StatsCalculator {

    /**
     * Izračuna aritmetično sredino (mean) vseh veljavnih rešitev.
     */
    public static long calculateMean(List<Solve> solves) {
        if (solves.isEmpty()) return -1;
        long total = 0;
        int count = 0;
        for (Solve s : solves) {
            if (s.getPenalty() == Solve.Penalty.DNF) continue;
            total += s.getEffectiveTimeMs();
            count++;
        }
        if (count == 0) return -1;
        return total / count;
    }

    /**
     * Izračuna standardni odklon (standard deviation) vseh veljavnih rešitev v milisekundah.
     */
    public static double calculateStandardDeviation(List<Solve> solves) {
        if (solves.isEmpty()) return -1;
        List<Long> validTimes = new ArrayList<>();
        long sum = 0;
        for (Solve s : solves) {
            if (s.getPenalty() == Solve.Penalty.DNF) continue;
            long t = s.getEffectiveTimeMs();
            validTimes.add(t);
            sum += t;
        }
        if (validTimes.size() <= 1) return 0.0;

        double mean = (double) sum / validTimes.size();
        double varianceSum = 0;
        for (long t : validTimes) {
            double diff = t - mean;
            varianceSum += diff * diff;
        }
        double variance = varianceSum / validTimes.size();
        return Math.sqrt(variance);
    }

    /**
     * Izračuna WCA povprečje N rešitev (npr. ao5, ao12, ao50, ao10).
     * Odstrani najhitrejši in najpočasnejši rezultat ter izračuna povprečje ostalih.
     */
    public static long calculateAverage(List<Solve> solves, int n) {
        if (solves.size() < n) return -1;
        List<Solve> subset = solves.subList(solves.size() - n, solves.size());
        
        List<Long> effectiveTimes = new ArrayList<>();
        int dnfCount = 0;
        for (Solve s : subset) {
            if (s.getPenalty() == Solve.Penalty.DNF) {
                dnfCount++;
                effectiveTimes.add(Long.MAX_VALUE);
            } else {
                effectiveTimes.add(s.getEffectiveTimeMs());
            }
        }

        // Za ao50 in več odstranimo 5 najboljših/najslabših, za manjše (ao5, ao12, ao10) pa 1 najboljši/najslabši.
        int trim = (n >= 50) ? 5 : (n >= 5 ? 1 : 0);

        if (dnfCount > trim) {
            return -1;
        }

        Collections.sort(effectiveTimes);

        long sum = 0;
        int count = 0;
        for (int i = trim; i < effectiveTimes.size() - trim; i++) {
            long t = effectiveTimes.get(i);
            if (t == Long.MAX_VALUE) return -1;
            sum += t;
            count++;
        }

        if (count == 0) return -1;
        return sum / count;
    }

    /**
     * Vrne najboljši čas (PB - Personal Best) med vsemi rešitvami.
     */
    public static long getBestTime(List<Solve> solves) {
        long best = Long.MAX_VALUE;
        for (Solve s : solves) {
            if (s.getPenalty() == Solve.Penalty.DNF) continue;
            long eff = s.getEffectiveTimeMs();
            if (eff < best) best = eff;
        }
        return best == Long.MAX_VALUE ? -1 : best;
    }

    /**
     * Vrne najboljše povprečje (best aoN) v celotni zgodovini rešitev.
     */
    public static long getBestAverage(List<Solve> solves, int n) {
        if (solves.size() < n) return -1;
        long bestAo = Long.MAX_VALUE;
        for (int i = n; i <= solves.size(); i++) {
            List<Solve> sub = solves.subList(i - n, i);
            long ao = calculateAverage(sub, n);
            if (ao > 0 && ao < bestAo) {
                bestAo = ao;
            }
        }
        return bestAo == Long.MAX_VALUE ? -1 : bestAo;
    }
}
