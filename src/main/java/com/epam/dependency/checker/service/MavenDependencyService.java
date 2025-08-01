package com.epam.dependency.checker.service;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.aether.RepositorySystem;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.resolution.VersionRangeRequest;
import org.eclipse.aether.resolution.VersionRangeResolutionException;
import org.eclipse.aether.resolution.VersionRangeResult;
import org.eclipse.aether.version.Version;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class MavenDependencyService {

    private final RepositorySystem repositorySystem;
    private final RepositorySystemSession repositorySystemSession;
    private final List<RemoteRepository> remoteRepositories;

    public MavenDependencyService(RepositorySystem repositorySystem,
                                  RepositorySystemSession repositorySystemSession,
                                  List<RemoteRepository> remoteRepositories) {
        this.repositorySystem = repositorySystem;
        this.repositorySystemSession = repositorySystemSession;
        this.remoteRepositories = remoteRepositories;
        log.info("MavenDependencyService instantiated");
    }

    /**
     * Retrieves the latest stable release version of a Maven dependency.
     * @param groupId The groupId of the dependency.
     * @param artifactId The artifactId of the dependency.
     * @return The latest stable version number.
     */
    @Tool(name = "get_latest_release", description = "Retrieves the latest stable release version of a Maven dependency.")
    public String getLatestRelease(
            @ToolParam(description = "The groupId of the Maven dependency.") String groupId,
            @ToolParam(description = "The artifactId of the Maven dependency.") String artifactId) {
        log.info("getLatestRelease called with groupId={}, artifactId={}", groupId, artifactId);
        try {
            VersionRangeResult rangeResult = buildRangeRequest(groupId, artifactId);
            Version latestVersion = rangeResult.getHighestVersion();
            String result = latestVersion != null ? latestVersion.toString() : "Version not found.";
            log.info("Latest version for {}:{} is {}", groupId, artifactId, result);
            return result;
        } catch (Exception e) {
            logVersionResolutionError(groupId, artifactId, e);
            return "Error: Could not retrieve latest version for " + groupId + ":" + artifactId;
        }
    }

    /**
     * Checks if a specific version of a Maven dependency exists.
     * @param groupId The groupId of the dependency.
     * @param artifactId The artifactId of the dependency.
     * @param version The specific version to check for.
     * @return A boolean indicating if the version exists.
     */
    @Tool(name = "check_maven_version_exists", description = "Checks if a specific version of a Maven dependency exists.")
    public boolean checkVersionExists(
            @ToolParam(description = "The groupId of the Maven dependency.") String groupId,
            @ToolParam(description = "The artifactId of the Maven dependency.") String artifactId,
            @ToolParam(description = "The version of the Maven dependency to check for.") String version) {
        log.info("checkVersionExists called with groupId={}, artifactId={}, version={}", groupId, artifactId, version);
        try {
            VersionRangeResult rangeResult = buildRangeRequest(groupId, artifactId);
            List<Version> availableVersions = rangeResult.getVersions();
            boolean exists = availableVersions.stream().anyMatch(v -> version.equals(v.toString()));
            log.info("Version {} for {}:{} exists: {}", version, groupId, artifactId, exists);
            return exists;
        } catch (Exception e) {
            logVersionResolutionError(groupId, artifactId, e);
            return false;
        }
    }

    private VersionRangeResult buildRangeRequest(String groupId, String artifactId) throws VersionRangeResolutionException {
        Artifact artifact = new DefaultArtifact(groupId, artifactId, null, "jar", "[0,)");
        VersionRangeRequest rangeRequest = new VersionRangeRequest();
        rangeRequest.setArtifact(artifact);
        rangeRequest.setRepositories(remoteRepositories);
        return repositorySystem.resolveVersionRange(repositorySystemSession, rangeRequest);
    }

    private static void logVersionResolutionError(String groupId, String artifactId, Exception e) {
        log.error("Error resolving version for {}:{}", groupId, artifactId);
        log.error(e.getMessage(), e);
    }

}