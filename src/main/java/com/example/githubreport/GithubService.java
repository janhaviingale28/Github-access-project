package com.example.githubreport;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

@Service
public class GithubService {

    @Value("${github.token}")
    private String token;

    @Value("${github.org}")
    private String org;

    private RestTemplate restTemplate = new RestTemplate();

    public Map<String, List<String>> getAccessReport() {

        Map<String, Set<String>> userRepoMap = new HashMap<>();

        String repoUrl = "https://api.github.com/users/" + org + "/repos";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.set("Accept", "application/vnd.github+json");

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<List> repoResponse = restTemplate.exchange(
                repoUrl, HttpMethod.GET, entity, List.class);

        List<Map<String, Object>> repos = repoResponse.getBody();

        if (repos == null) return new HashMap<>();

        for (Map<String, Object> repo : repos) {

            String repoName = (String) repo.get("name");

            // ✅ Owner (तू स्वतः) add
            userRepoMap.putIfAbsent(org, new HashSet<>());
            userRepoMap.get(org).add(repoName);

            String collabUrl = "https://api.github.com/repos/" + org + "/" + repoName + "/collaborators";

            try {
                ResponseEntity<List> collabResponse = restTemplate.exchange(
                        collabUrl, HttpMethod.GET, entity, List.class);

                List<Map<String, Object>> users = collabResponse.getBody();

                if (users == null) continue;

                for (Map<String, Object> user : users) {

                    String username = (String) user.get("login");

                    userRepoMap.putIfAbsent(username, new HashSet<>());
                    userRepoMap.get(username).add(repoName);
                }

            } catch (Exception e) {
                System.out.println("⚠️ Skipping repo (no access): " + repoName);
            }
        }

        // 👉 Set → List convert
        Map<String, List<String>> result = new HashMap<>();

        for (String user : userRepoMap.keySet()) {
            result.put(user, new ArrayList<>(userRepoMap.get(user)));
        }

        return result;
    }
}