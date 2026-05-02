package com.socketchat.communs;

public interface Loggable {

    default void logInfo(String message) {
        System.out.println(buildLogMessage(message));
    }

    default void logError(String message) {
        System.err.println(buildLogMessage(message));
    }

    default String buildLogMessage(String message) {
        return buildInfo() + ' ' + message;
    }

    String buildInfo();
}
