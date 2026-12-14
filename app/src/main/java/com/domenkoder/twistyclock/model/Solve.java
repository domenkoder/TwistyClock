package com.domenkoder.twistyclock.model;

import org.json.JSONException;
import org.json.JSONObject;

public class Solve {
    public enum Penalty {
        NONE, PLUS_2, DNF
    }

    private long id;
    private long timeMs;
    private String scramble;
    private Penalty penalty;
    private long timestamp;

    public Solve(long id, long timeMs, String scramble, Penalty penalty, long timestamp) {
        this.id = id;
        this.timeMs = timeMs;
        this.scramble = scramble;
        this.penalty = penalty;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public long getTimeMs() { return timeMs; }
    public String getScramble() { return scramble; }
    public Penalty getPenalty() { return penalty; }
    public void setPenalty(Penalty penalty) { this.penalty = penalty; }
    public long getTimestamp() { return timestamp; }

    public long getEffectiveTimeMs() {
        if (penalty == Penalty.DNF) return -1;
        if (penalty == Penalty.PLUS_2) return timeMs + 2000;
        return timeMs;
    }

    public String getFormattedTime() {
        if (penalty == Penalty.DNF) return "DNF";
        long effective = getEffectiveTimeMs();
        String base = formatMs(effective);
        if (penalty == Penalty.PLUS_2) {
            return base + "+";
        }
        return base;
    }

    public static String formatMs(long ms) {
        if (ms < 0) return "DNF";
        long totalSeconds = ms / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        long millis = (ms % 1000) / 10; // two decimal digits

        if (minutes > 0) {
            return String.format("%d:%02d.%02d", minutes, seconds, millis);
        } else {
            return String.format("%d.%02d", seconds, millis);
        }
    }

    public JSONObject toJSON() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("timeMs", timeMs);
        obj.put("scramble", scramble);
        obj.put("penalty", penalty.name());
        obj.put("timestamp", timestamp);
        return obj;
    }

    public static Solve fromJSON(JSONObject obj) throws JSONException {
        long id = obj.getLong("id");
        long timeMs = obj.getLong("timeMs");
        String scramble = obj.getString("scramble");
        Penalty penalty = Penalty.valueOf(obj.getString("penalty"));
        long timestamp = obj.getLong("timestamp");
        return new Solve(id, timeMs, scramble, penalty, timestamp);
    }
}
