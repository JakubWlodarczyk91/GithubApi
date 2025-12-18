package com.wlod.githubapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.DefaultUriBuilderFactory;

import java.util.List;
import java.util.Map;

@Component
class GithubClient {

    private final RestTemplate restTemplate;

    GithubClient(@Value("${github.api.url:https://api.github.com}") String githubApiUrl) {

        this.restTemplate = new RestTemplate();

        this.restTemplate.setUriTemplateHandler(
                new DefaultUriBuilderFactory(githubApiUrl)
        );

        this.restTemplate.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().add(
                    HttpHeaders.ACCEPT,
                    "application/vnd.github.v3+json"
            );
            return execution.execute(request, body);
        });
    }

    List<Map<String, Object>> getRepositories(String username) {
        try {
            return restTemplate.exchange(
                    "/users/{username}/repos",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {},
                    username
            ).getBody();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new GithubUserNotFoundException(username);
        }
    }

    List<Map<String, Object>> getBranches(String owner, String repo) {
        return restTemplate.exchange(
                "/repos/{owner}/{repo}/branches",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {},
                owner,
                repo
        ).getBody();
    }
}
