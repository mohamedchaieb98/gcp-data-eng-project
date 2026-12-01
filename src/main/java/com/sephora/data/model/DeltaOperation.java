package com.sephora.data.model;

import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.util.LinkedHashMap;
import java.util.Map;

public class DeltaOperation {

    private String action;     // "INSERT", "UPDATE" or "DELETE"
    private String timestamp;  // ISO format, so it sorts correctly as text
    private final Map<String, Object> fields = new LinkedHashMap<>();

    public DeltaOperation() {}  // required by Jackson

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public Map<String, Object> getFields() { return fields; }

    public void setFields(Map<String, Object> fields) {
        this.fields.clear();
        this.fields.putAll(fields);
    }

    // Called by Jackson for every top-level key that is not action or timestamp
    @JsonAnySetter
    public void addField(String name, Object value) {
        fields.put(name, value);
    }

    @Override
    public String toString() {
        return "DeltaOperation{action=" + action + ", timestamp=" + timestamp
                + ", fields=" + fields + "}";
    }
}