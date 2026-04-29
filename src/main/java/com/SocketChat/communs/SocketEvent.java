package com.SocketChat.communs;

import java.util.HashMap;
import java.util.Map;

import lombok.Getter;

@Getter
public class SocketEvent {

    public enum EventType {
        CLIENT_IN, CLIENT_OUT, LOGIN, MESSAGE, FILE
    }

    public enum DataType {
        FROM, TO, CONTENT
    }

    private final EventType type;
    private final Map<DataType, Object> data;

    public SocketEvent(EventType eventType) {
        this.type = eventType;
        this.data = new HashMap<>();
    }

    public void addData(DataType dataType, Object value) {
        data.put(dataType, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getData(DataType dataType) {
        return (T) data.get(dataType);
    }
}
