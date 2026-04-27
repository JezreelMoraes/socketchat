package com.SocketChat.communs;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import lombok.Getter;

@Getter
public class Message implements Serializable {

    public enum DataType {
        SUCCESS, MESSAGE, TO_ID, REASON, FILE_NAME, FILE_DATA
    }

    private final String senderId;
    private final Map<DataType, Object> data;

    public Message(String senderId) {
        this.senderId = senderId;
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
