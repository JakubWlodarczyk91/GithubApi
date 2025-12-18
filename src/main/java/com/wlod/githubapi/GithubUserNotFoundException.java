package com.wlod.githubapi;

public class GithubUserNotFoundException extends RuntimeException {
    public GithubUserNotFoundException(String username) {
        super("GitHub user '" + username + "' not found");
    }
}
