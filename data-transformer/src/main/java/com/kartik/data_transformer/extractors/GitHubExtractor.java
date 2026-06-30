package com.kartik.data_transformer.extractors;

import com.kartik.data_transformer.models.SourceRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class GitHubExtractor implements SourceExtractor{
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String getSourceName() {
        return "github";
    }

    @Override
    public SourceRecord extract(Object input) throws Exception {
        String url = (String) input;
        String username = url.replaceAll(".*github\\.com/([^/]+).*", "$1");
        String apiUrl = "https://api.github.com/users/" + username;

        Map<String, Object> userData = restTemplate.getForObject(
                apiUrl,
                Map.class
        );

        String repoUrl = "https://api.github.com/users/" + username + "/repos";
        List<Map<String, Object>> repos = restTemplate.getForObject(
                repoUrl,
                List.class
        );

        Map<String, Object> fields = new HashMap<>();

        if(userData != null){
            fields.put("full_name", userData.get("name"));
            fields.put("bio", userData.get("bio"));
            fields.put("location", userData.get("location"));
            fields.put("github_url", userData.get("html_url"));
            fields.put("blog", userData.get("blog"));
        }

        if(repos != null){
            Set<String> languages = repos.stream()
                    .map(r -> (String) r.get("language"))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            fields.put("skills_raw", new ArrayList<>(languages));
        }
        return SourceRecord.builder()
                .sourceName(getSourceName())
                .rawFields(fields)
                .sourceReliability(0.75)
                .build();
    }

    @Override
    public boolean supports(Object input) {
        return input instanceof String && ((String) input).contains("github.com");
    }
}
