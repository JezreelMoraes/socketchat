package com.SocketChat.communs;

import java.util.HashMap;
import java.util.Map;

import org.java_websocket.WebSocket;

import lombok.Getter;
import lombok.Setter;

@Getter
public class SocketEvent {

    public enum Type {
        CLIENT_ON, CLIENT_OFF, LOGIN, READ, MESSAGE, FILE
    }

    public enum DataType {
        FROM, TO, CONTENT
    }

    private final Type type;
    private final Map<DataType, Object> data;

    @Setter
    private WebSocket socket;

    public SocketEvent(Type type) {
        this.type = type;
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
