package com.google.gson;
public abstract class JsonElement {
    public JsonObject getAsJsonObject() { return (JsonObject) this; }
    public String getAsString() { return ""; }
    public long getAsLong() { return 0L; }
}
