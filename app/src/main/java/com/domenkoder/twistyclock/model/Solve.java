package com.domenkoder.twistyclock.model;

import org.json.JSONException;
import org.json.JSONObject;
import java.util.Locale;

/**
 * Predstavlja posamezno rešitev (solve) Rubikove kocke s časom, premešalcem, kaznijo, časovno oznako
 * in pripadajočo sejo (sessionId).
 */
public class Solve {
    public enum Penalty {
        NONE, PLUS_2, DNF
    }

    private final long id;
    private final long timeMs;
    private final String scramble;
    private Penalty penalty;
    private final long timestamp;
    private final String sessionId;

    public Solve(long id, long timeMs, String scramble, Penalty penalty, long timestamp, String sessionId) {
        this.id = id;
        this.timeMs = timeMs;
        this.scramble = scramble;
        this.penalty = penalty;
        this.timestamp = timestamp;
        this.sessionId = sessionId != null ? sessionId : "default_session";
    }

    public long getId() { return id; }
    public long getTimeMs() { return timeMs; }
    public String getScramble() { return scramble; }
    public Penalty getPenalty() { return penalty; }
    public void setPenalty(Penalty penalty) { this.penalty = penalty; }
    public long getTimestamp() { return timestamp; }
    public String getSessionId() { return sessionId; }

    /**
     * Vrne dejanski čas rešitve ob upoštevanju kazni (+2 ali DNF).
     */
    public long getEffectiveTimeMs() {
        if (penalty == Penalty.DNF) return -1;
        if (penalty == Penalty.PLUS_2) return timeMs + 2000;
        return timeMs;
    }

    /**
     * Vrne lepo formatiran niz časa (npr. "12.34" ali "1:05.67+").
     */
    public String getFormattedTime(boolean showThreeDecimals) {
        if (penalty == Penalty.DNF) return "DNF";
        long effective = getEffectiveTimeMs();
        String base = formatMs(effective, showThreeDecimals);
        if (penalty == Penalty.PLUS_2) {
            return base + "+";
        }
        return base;
    }

    public String getFormattedTime() {
        return getFormattedTime(false);
    }

    /**
     * Statična metoda za formatiranje milisekund v zapis MM:SS.ms (2 ali 3 decimalke).
     */
    public static String formatMs(long ms, boolean showThreeDecimals) {
        if (ms < 0) return "DNF";
        long totalSeconds = ms / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        if (showThreeDecimals) {
            long millis = ms % 1000; // tri decimalke
            if (minutes > 0) {
                return String.format(Locale.getDefault(), "%d:%02d.%03d", minutes, seconds, millis);
            } else {
                return String.format(Locale.getDefault(), "%d.%03d", seconds, millis);
            }
        } else {
            long millis = (ms % 1000) / 10; // dve decimalki
            if (minutes > 0) {
                return String.format(Locale.getDefault(), "%d:%02d.%02d", minutes, seconds, millis);
            } else {
                return String.format(Locale.getDefault(), "%d.%02d", seconds, millis);
            }
        }
    }

    public static String formatMs(long ms) {
        return formatMs(ms, false);
    }

    /**
     * Pretvori rešitev v JSON objekt.
     */
    public JSONObject toJSON() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("timeMs", timeMs);
        obj.put("scramble", scramble);
        obj.put("penalty", penalty.name());
        obj.put("timestamp", timestamp);
        obj.put("sessionId", sessionId);
        return obj;
    }

    /**
     * Ustvari objekt rešitve iz JSON objekta.
     */
    public static Solve fromJSON(JSONObject obj) throws JSONException {
        long id = obj.getLong("id");
        long timeMs = obj.getLong("timeMs");
        String scramble = obj.getString("scramble");
        Penalty penalty = Penalty.valueOf(obj.getString("penalty"));
        long timestamp = obj.getLong("timestamp");
        String sessionId = obj.has("sessionId") ? obj.getString("sessionId") : "default_session";
        return new Solve(id, timeMs, scramble, penalty, timestamp, sessionId);
    }
}
