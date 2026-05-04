package com.socketchat.server;

import java.time.LocalDateTime;

import com.socketchat.communs.EventData;
import com.socketchat.communs.enums.MessageDirection;

public record MessageEvent (
    String toNumber,
    String fromNumber,
    String content,
    MessageDirection direction,
    LocalDateTime date,
    boolean read
) implements EventData { }
