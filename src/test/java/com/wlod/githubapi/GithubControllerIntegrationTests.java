package com.wlod.githubapi;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class GithubControllerIntegrationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private WireMockServer wireMockServer;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(options().port(8089));
        wireMockServer.start();
        WireMock.configureFor("localhost", 8089);

        System.setProperty("github.api.url", "http://localhost:8089");
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
        System.clearProperty("github.api.url");
    }

    @Test
    void shouldReturnRepositoriesWithBranchesForExistingUser() {
        String username = "octocat";

        // Mock listy repozytoriów – 7 elementów, w tym 1 z fork: true (zostanie odfiltrowany)
        WireMock.stubFor(WireMock.get("/users/octocat/repos")
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("repos-octocat-full.json")));

        // Mock branchy tylko dla nie-forkowanych repozytoriów (6 sztuk)
        WireMock.stubFor(WireMock.get("/repos/octocat/git-consortium/branches")
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("branches-git-consortium.json")));

        WireMock.stubFor(WireMock.get("/repos/octocat/hello-worId/branches")
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("branches-hello-worId.json")));

        WireMock.stubFor(WireMock.get("/repos/octocat/Hello-World/branches")
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("branches-hello-world.json")));

        WireMock.stubFor(WireMock.get("/repos/octocat/octocat.github.io/branches")
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("branches-octocat-github-io.json")));

        WireMock.stubFor(WireMock.get("/repos/octocat/Spoon-Knife/branches")
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("branches-spoon-knife.json")));

        WireMock.stubFor(WireMock.get("/repos/octocat/test-repo1/branches")
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("branches-test-repo1.json")));

        // Wywołanie endpointu
        ResponseEntity<List> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/github/" + username + "/repositories",
                List.class);

        // Asercje
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> repositories = (List<Map<String, Object>>) response.getBody();

        // Po odfiltrowaniu forków powinno być dokładnie 6 repozytoriów
        assertThat(repositories).hasSize(6);

        // Sprawdzenie nazw repozytoriów (kolejność nie jest gwarantowana)
        assertThat(repositories)
                .extracting("repositoryName")
                .containsExactlyInAnyOrder(
                        "git-consortium",
                        "hello-worId",
                        "Hello-World",
                        "octocat.github.io",
                        "Spoon-Knife",
                        "test-repo1"
                );

        // Forkowane repozytorium nie powinno się pojawić
        assertThat(repositories)
                .extracting("repositoryName")
                .doesNotContain("some-forked-project");

        // Sprawdzenie ogólnej struktury każdego repozytorium
        assertThat(repositories).allSatisfy(repo -> {
            assertThat(repo.get("repositoryName")).isInstanceOf(String.class);
            assertThat(repo.get("ownerLogin")).isEqualTo("octocat");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> branches = (List<Map<String, Object>>) repo.get("branches");
            assertThat(branches).isNotEmpty();
            assertThat(branches).allSatisfy(branch -> {
                assertThat(branch.get("name")).isInstanceOf(String.class);
                assertThat(branch.get("lastCommitSha")).isInstanceOf(String.class);
            });
        });

        // Szczegółowe sprawdzenie dwóch wybranych repozytoriów
        Map<String, Object> helloWorld = repositories.stream()
                .filter(r -> "Hello-World".equals(r.get("repositoryName")))
                .findFirst().orElseThrow();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> helloWorldBranches = (List<Map<String, Object>>) helloWorld.get("branches");
        assertThat(helloWorldBranches).hasSize(3);
        assertThat(helloWorldBranches)
                .extracting("name")
                .containsExactlyInAnyOrder("master", "octocat-patch-1", "test");

        Map<String, Object> spoonKnife = repositories.stream()
                .filter(r -> "Spoon-Knife".equals(r.get("repositoryName")))
                .findFirst().orElseThrow();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> spoonKnifeBranches = (List<Map<String, Object>>) spoonKnife.get("branches");
        assertThat(spoonKnifeBranches).hasSize(3);
        assertThat(spoonKnifeBranches)
                .extracting("name")
                .containsExactlyInAnyOrder("change-the-title", "main", "test-branch");
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() {
        String username = "nonexistentuser123";

        WireMock.stubFor(WireMock.get("/users/nonexistentuser123/repos")
                .willReturn(WireMock.aResponse().withStatus(404)));

        ResponseEntity<Map> response = restTemplate.getForEntity(
                "/api/github/" + username + "/repositories", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody())
                .containsEntry("status", 404)
                .containsEntry("message", "GitHub user 'nonexistentuser123' not found");
    }
}