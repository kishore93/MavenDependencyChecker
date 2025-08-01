package com.epam.dependency.checker.config;

import org.eclipse.aether.repository.RemoteRepository;

public record RepositoryConfig(String alias, String url, String type) {

    public RemoteRepository toRemoteRepository() {
        return new RemoteRepository.Builder(alias(), type(), url()).build();
    }

}
