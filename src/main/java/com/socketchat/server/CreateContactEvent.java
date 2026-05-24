package com.socketchat.server;

import com.socketchat.communs.EventData;

public record CreateContactEvent(String name, String number) implements EventData { }
