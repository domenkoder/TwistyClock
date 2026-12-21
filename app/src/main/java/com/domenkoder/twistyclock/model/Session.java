package com.domenkoder.twistyclock.model;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Predstavlja posamezno sejo reševanja (npr. Privzeta seja, One-Handed, Blindfolded),
 * podobno kot v aplikaciji Twisty Timer.
 */
public class Session {
    private String id;
    private String name;

    public Session(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Pretvori objekt seje v JSON zapis za shranjevanje.
     */
    public JSONObject toJSON() throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("id", id);
        obj.put("name", name);
        return obj;
    }

    /**
     * Ustvari objekt seje iz JSON zapisa.
     */
    public static Session fromJSON(JSONObject obj) throws JSONException {
        String id = obj.getString("id");
        String name = obj.getString("name");
        return new Session(id, name);
    }
}
