package com.socketchat.communs;

import com.socketchat.communs.enums.SocketEventType;

public record SocketEventResponse<T extends EventData>(
    SocketEventType type,
    T data
) {}
