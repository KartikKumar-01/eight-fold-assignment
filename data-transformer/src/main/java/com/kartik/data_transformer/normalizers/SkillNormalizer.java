package com.kartik.data_transformer.normalizers;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SkillNormalizer {
    private static final Map<String, String> SKILL_MAP = Map.ofEntries(
            Map.entry("js", "JavaScript"),
            Map.entry("javascript", "JavaScript"),
            Map.entry("ts", "TypeScript"),
            Map.entry("typescript", "TypeScript"),
            Map.entry("py", "Python"),
            Map.entry("python", "Python"),
            Map.entry("cpp", "C++"),
            Map.entry("c++", "C++"),
            Map.entry("c#", "C#"),
            Map.entry("node", "Node.js"),
            Map.entry("nodejs", "Node.js"),
            Map.entry("reactjs", "React"),
            Map.entry("react.js", "React"),
            Map.entry("spring", "Spring Framework"),
            Map.entry("springboot", "Spring Boot"),
            Map.entry("spring boot", "Spring Boot"),
            Map.entry("aws", "Amazon Web Services"),
            Map.entry("gcp", "Google Cloud Platform"),
            Map.entry("sql", "SQL"),
            Map.entry("postgres", "PostgreSQL"),
            Map.entry("postgresql", "PostgreSQL"),
            Map.entry("mongo", "MongoDB"),
            Map.entry("mongodb", "MongoDB")
    );

    public String normalize(String raw){
        if(raw == null) return null;
        String lower = raw.trim().toLowerCase();
        return SKILL_MAP.getOrDefault(
                lower,
                raw.trim().substring(0, 1).toUpperCase() + raw.trim().substring(1)
        );
    }
}
