package com.SocketChat.server;

import java.net.InetSocketAddress;

public record ClientData(
    String hostName,
    String hostString,
    int port
) {
    public static ClientData from(InetSocketAddress inetSocketAddress) {
        return new ClientData(
            inetSocketAddress.getHostName(),
            inetSocketAddress.getHostString(),
            inetSocketAddress.getPort()
        );
    }
}
