package com.example.githubreport.service;

import com.example.githubreport.client.GitHubClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GitHubService {

    private final GitHubClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${github.org}")
    private String org;

    public GitHubService(GitHubClient client) {
        this.client = client;
    }

    public Map<String, List<String>> generateReport() {
        Map<String, List<String>> result = new HashMap<>();

        try {
            String repoResponse = client.get(
                    "https://api.github.com/orgs/" + org + "/repos"
            );

            JsonNode repos = mapper.readTree(repoResponse);

            for (JsonNode repo : repos) {
                String repoName = repo.get("name").asText();

                String collabResponse = client.get(
                        "https://api.github.com/repos/" + org + "/" + repoName + "/collaborators"
                );

                JsonNode users = mapper.readTree(collabResponse);

                for (JsonNode user : users) {
                    String username = user.get("login").asText();

                    result
                        .computeIfAbsent(username, k -> new ArrayList<>())
                        .add(repoName);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Error fetching GitHub data", e);
        }

        return result;
    }
}
