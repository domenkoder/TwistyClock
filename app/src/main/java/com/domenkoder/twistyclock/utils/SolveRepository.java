package com.domenkoder.twistyclock.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.domenkoder.twistyclock.model.Solve;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Repozitorij za shranjevanje in nalaganje rešitev v SharedPreferences v obliki JSON niza (brez baze podatkov).
 */
public class SolveRepository {
    private static final String PREF_NAME = "twistyclock_prefs";
    private static final String KEY_SOLVES = "solves_json";

    /**
     * Shrani seznam rešitev v SharedPreferences.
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
     * Naloži seznam rešitev iz SharedPreferences.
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
}
