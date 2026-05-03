package com.socketchat.server.service;

import com.socketchat.server.model.FileContent;

public class FileContentService extends BaseService {

    public FileContent save(String name, String extension, String type, byte[] content) {
        return withNewTransaction(entityManager -> {
            FileContent file = new FileContent(
                name, extension, type, content.length, content
            );

            entityManager.persist(file);
            return file;
        });
    }

    public FileContent find(Long id) {
        return query(entityManager -> {
            return entityManager.find(FileContent.class, id);
        });
    }
}
