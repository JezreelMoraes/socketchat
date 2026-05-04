package com.socketchat.server.service;

import java.util.Optional;

import com.socketchat.server.ChatServer;
import com.socketchat.server.model.FileContent;

public class FileContentService extends BaseService {

    private final ChatServer server;

    public FileContentService(ChatServer server) {
        this.server = server;
    }

    public static FileContent save(String name, String extension, String type, byte[] content) {
        return withNewTransaction(entityManager -> {
            FileContent file = new FileContent(
                name, extension, type, content.length, content
            );

            entityManager.persist(file);
            return file;
        });
    }

    public static Optional<FileContent> find(Long id) {
        return query(entityManager -> {
            return Optional.of(entityManager.find(FileContent.class, id));
        });
    }

    @Override
    public String buildInfo() {
        return "[FileContentService]";
    }
}
