package com.socketchat.server;

import java.util.Date;

import com.socketchat.communs.EventData;

public record MessageEvent (
    String toNumber,
    String fromNumber,
    String content,
    Date date,
    boolean read
) implements EventData { }
