package com.wlod.githubapi;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
class GithubService {

    private final GithubClient client;

    GithubService(GithubClient client) {
        this.client = client;
    }

    List<Map<String, Object>> getRepositories(String username) {

        List<Map<String, Object>> repositories = client.getRepositories(username);

        return repositories.stream()
                .filter(repo -> Boolean.FALSE.equals(repo.get("fork")))
                .map(repo -> {

                    String repoName = (String) repo.get("name");
                    Map<String, Object> owner = (Map<String, Object>) repo.get("owner");
                    String ownerLogin = (String) owner.get("login");

                    List<Map<String, Object>> branches =
                            client.getBranches(ownerLogin, repoName)
                                    .stream()
                                    .map(branch -> Map.<String, Object>of(
                                            "name", branch.get("name"),
                                            "lastCommitSha",
                                            ((Map<String, Object>) branch.get("commit")).get("sha")
                                    ))
                                    .toList();

                    return Map.<String, Object>of(
                            "repositoryName", repoName,
                            "ownerLogin", ownerLogin,
                            "branches", branches
                    );
                })
                .toList();
    }
}
