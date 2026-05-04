package com.socketchat.server;

import com.socketchat.communs.EventData;

public record FileEvent(String from, String content) implements EventData { }
