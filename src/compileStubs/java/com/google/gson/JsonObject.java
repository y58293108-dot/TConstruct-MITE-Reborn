package com.google.gson;
import java.util.LinkedHashMap;
import java.util.Map;
public final class JsonObject extends JsonElement {
    private final Map<String, Object> map = new LinkedHashMap<>();
    public void addProperty(String k, String v) { map.put(k, v); }
    public void addProperty(String k, Number v) { map.put(k, v); }
    public JsonElement get(String k) {
        final Object val = map.get(k);
        return new JsonElement() {
            @Override public String getAsString() { return val == null ? "" : String.valueOf(val); }
            @Override public long getAsLong() { return val instanceof Number ? ((Number) val).longValue() : 0L; }
        };
    }
}
