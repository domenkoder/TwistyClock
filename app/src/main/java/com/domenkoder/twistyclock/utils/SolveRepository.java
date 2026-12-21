package com.domenkoder.twistyclock.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.domenkoder.twistyclock.model.Session;
import com.domenkoder.twistyclock.model.Solve;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Repozitorij za shranjevanje in nalaganje rešitev ter sej v SharedPreferences (brez zunanje baze podatkov).
 * Podpira tudi izvoz in uvoz podatkov (JSON backup/restore).
 */
public class SolveRepository {
    private static final String PREF_NAME = "twistyclock_prefs";
    private static final String KEY_SOLVES = "solves_json";
    private static final String KEY_SESSIONS = "sessions_json";
    private static final String KEY_ACTIVE_SESSION = "active_session_id";

    /**
     * Shrani seznam vseh rešitev v SharedPreferences.
     */
    public static void saveSolves(Context context, List<Solve> solves) {
        try {
            JSONArray arr = new JSONArray();
            for (Solve s : solves) {
                arr.put(s.toJSON());
            }
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_SOLVES, arr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Naloži seznam vseh rešitev iz SharedPreferences.
     */
    public static List<Solve> loadSolves(Context context) {
        List<Solve> solves = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_SOLVES, null);
        if (json != null) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    solves.add(Solve.fromJSON(obj));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return solves;
    }

    /**
     * Naloži rešitve samo za določeno sejo (session).
     */
    public static List<Solve> loadSolvesForSession(Context context, String sessionId) {
        List<Solve> allSolves = loadSolves(context);
        List<Solve> sessionSolves = new ArrayList<>();
        for (Solve s : allSolves) {
            if (s.getSessionId().equals(sessionId)) {
                sessionSolves.add(s);
            }
        }
        return sessionSolves;
    }

    /**
     * Naloži seznam vseh sej (Sessions). Če ni nobene, vrne privzeto sejo.
     */
    public static List<Session> loadSessions(Context context) {
        List<Session> sessions = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_SESSIONS, null);
        if (json != null) {
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    sessions.add(Session.fromJSON(arr.getJSONObject(i)));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        if (sessions.isEmpty()) {
            sessions.add(new Session("default_session", "Privzeta seja (Session 1)"));
            saveSessions(context, sessions);
        }
        return sessions;
    }

    /**
     * Shrani seznam sej v SharedPreferences.
     */
    public static void saveSessions(Context context, List<Session> sessions) {
        try {
            JSONArray arr = new JSONArray();
            for (Session s : sessions) {
                arr.put(s.toJSON());
            }
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_SESSIONS, arr.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Vrne ID trenutno aktivne seje.
     */
    public static String getActiveSessionId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_ACTIVE_SESSION, "default_session");
    }

    /**
     * Nastavi ID trenutno aktivne seje.
     */
    public static void setActiveSessionId(Context context, String sessionId) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_ACTIVE_SESSION, sessionId).apply();
    }

    /**
     * Izvozi vse podatke (seje in rešitve) v JSON niz (Backup).
     */
    public static String exportDataToJson(Context context) {
        try {
            JSONObject root = new JSONObject();
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            root.put("solves", new JSONArray(prefs.getString(KEY_SOLVES, "[]")));
            root.put("sessions", new JSONArray(prefs.getString(KEY_SESSIONS, "[]")));
            root.put("activeSession", getActiveSessionId(context));
            return root.toString(2);
        } catch (JSONException e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * Uvozi podatke iz JSON niza (Restore).
     */
    public static boolean importDataFromJson(Context context, String jsonStr) {
        try {
            JSONObject root = new JSONObject(jsonStr);
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            if (root.has("solves")) {
                editor.putString(KEY_SOLVES, root.getJSONArray("solves").toString());
            }
            if (root.has("sessions")) {
                editor.putString(KEY_SESSIONS, root.getJSONArray("sessions").toString());
            }
            if (root.has("activeSession")) {
                editor.putString(KEY_ACTIVE_SESSION, root.getString("activeSession"));
            }
            editor.apply();
            return true;
        } catch (JSONException e) {
            e.printStackTrace();
            return false;
        }
    }
}
