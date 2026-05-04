package com.socketchat.communs;

import com.google.gson.JsonObject;
import com.socketchat.communs.enums.SocketEventType;

public record RawSocketEventRequest(
    SocketEventType type,
    JsonObject data
) {}
