package com.kartik.data_transformer.merger;

import com.kartik.data_transformer.models.*;
import com.kartik.data_transformer.normalizers.CountryNormalizer;
import com.kartik.data_transformer.normalizers.DateNormalizer;
import com.kartik.data_transformer.normalizers.PhoneNormalizer;
import com.kartik.data_transformer.normalizers.SkillNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class CandidateMerger {
    private final PhoneNormalizer phoneNormalizer;
    private final DateNormalizer dateNormalizer;
    private final SkillNormalizer skillNormalizer;
    private final CountryNormalizer countryNormalizer;

    public CanonicalProfile merge(List<SourceRecord> sources){
        CanonicalProfile.CanonicalProfileBuilder builder = CanonicalProfile.builder();
        List<ProvenanceEntry> provenance = new ArrayList<>();

        sources.sort((a, b) -> Double.compare(b.getSourceReliability(), a.getSourceReliability()));

        String name = resolveString(sources, "full_name", provenance);
        builder.fullName(name);

        List<String> emails = resolveList(sources, "emails", provenance);
        builder.emails(emails);

        List<String> rawPhones = resolveList(sources, "phones", provenance);
        List<String> phones = rawPhones.stream()
                .map(p -> phoneNormalizer.normalize(p, "IN"))
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        builder.phones(phones);

        Map<String, String> location = resolveLocation(sources, provenance);
        builder.location(location);

        Map<String, List<String>> links = resolveLinks(sources, provenance);
        builder.links(links);

        String headline = resolveString(sources, "headline", provenance);
        if(headline == null){
            headline = resolveString(sources, "bio", provenance);
        }
        builder.headline(headline);

        List<Skill> skills = mergeSkills(sources, provenance);
        builder.skills(skills);

        List<Experience> experience = mergeExperience(sources, provenance);
        builder.experience(experience);

        List<Education> education = mergeEducation(sources, provenance);
        builder.education(education);

        builder.provenance(provenance);
        builder.candidateId(UUID.randomUUID().toString());

        return builder.build();
    }

    private List<Education> mergeEducation(List<SourceRecord> sources, List<ProvenanceEntry> provenance) {
        List<Education> educations = new ArrayList<>();
        for(SourceRecord src : sources){
            Object raw = src.getRawFields().get("education");
            if(raw instanceof List){
                for(Object item : (List<?>) raw){
                    if(item instanceof Map){
                        Map<String, Object> edu = (Map<String, Object>) item;
                        educations.add(
                                Education.builder()
                                        .institution(getString(edu, "institution"))
                                        .degree(getString(edu, "degree"))
                                        .field(getString(edu, "field"))
                                        .endYear(getString(edu, "end_year"))
                                        .build()
                        );
                    }
                }
                if(!educations.isEmpty()){
                    provenance.add(
                            ProvenanceEntry.builder()
                                    .field("education")
                                    .source(src.getSourceName())
                                    .method("direct")
                                    .build()
                    );
                    break;
                }
            }
        }
        return educations;
    }

    private List<Experience> mergeExperience(List<SourceRecord> sources, List<ProvenanceEntry> provenance) {
        List<Experience> experiences = new ArrayList<>();
        for(SourceRecord src : sources){
            Object raw = src.getRawFields().get("experience");
            if(raw instanceof List){
                for(Object item : (List<?>) raw){
                    if(item instanceof Map){
                        Map<String, Object> exp = (Map<String, Object>) item;
                        experiences.add(Experience.builder()
                                .company(getString(exp, "company"))
                                .title(getString(exp, "title"))
                                .start(dateNormalizer.normalize(
                                        getString(exp, "start")
                                ))
                                .end(dateNormalizer.normalize(
                                        getString(exp, "end")
                                ))
                                .summary(getString(exp, "summary"))
                                .build()
                        );
                    }
                }
                if (!experiences.isEmpty()) {
                    provenance.add(ProvenanceEntry.builder()
                            .field("experience")
                            .source(src.getSourceName())
                            .method("direct")
                            .build());
                    break;
                }
            }
        }
        return experiences;
    }

    private String getString(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

    private List<Skill> mergeSkills(List<SourceRecord> sources, List<ProvenanceEntry> provenance) {
        Map<String, Skill> skillMap = new LinkedHashMap<>();

        for(SourceRecord src : sources){
            Object raw = src.getRawFields().get("skills_raw");
            List<String> rawSkills = new ArrayList<>();

            if(raw instanceof List){
                ((List<?>) raw).forEach(s -> rawSkills.add(s.toString()));
            }else if(raw instanceof String){
                rawSkills.addAll(Arrays.asList(
                        ((String) raw).split("[,;]")
                ));
            }

            for(String skillRaw : rawSkills){
                String canonical = skillNormalizer.normalize(skillRaw);
                skillMap.merge(
                        canonical,
                        Skill.builder()
                                .name(canonical)
                                .confidence(src.getSourceReliability())
                                .sources(new ArrayList<>(
                                        List.of(src.getSourceName())
                                ))
                                .build(),
                        (existing, newSkill) -> {
                            existing.getSources().add(src.getSourceName());
                            existing.setConfidence(Math.min(1.0, existing.getConfidence() + 0.1));
                            return existing;
                        }
                );
            }
        }
        if(!skillMap.isEmpty()){
            provenance.add(ProvenanceEntry.builder()
                    .field("skills")
                    .method("canonical")
                    .build());
        }
        return new ArrayList<>(skillMap.values());
    }

    private Map<String, List<String>> resolveLinks(List<SourceRecord> sources, List<ProvenanceEntry> provenance) {
        Map<String, List<String>> links = new HashMap<>();

        for(SourceRecord src : sources){
            Map<String, Object> fields = src.getRawFields();
            addLink(links, "linkedin", fields, "linkedin_url");
            addLink(links, "github", fields, "github_url");
            addLink(links, "portfolio", fields, "blog");
        }
        if(!links.isEmpty()){
            provenance.add(ProvenanceEntry.builder()
                    .field("links")
                    .source("multiple")
                    .method("collected")
                    .build());
        }
        return links;
    }

    private void addLink(Map<String, List<String>> links, String key, Map<String, Object> fields, String fieldKey) {
        Object val = fields.get(fieldKey);
        if(val instanceof String && !((String) val).isBlank()){
            links.computeIfAbsent(key, k -> new ArrayList<>()).add((String) val);
        }
    }

    private Map<String, String> resolveLocation(List<SourceRecord> sources, List<ProvenanceEntry> provenance) {
        Map<String, String> location = new HashMap<>();

        for(SourceRecord src : sources){
            Object val = src.getRawFields().get("location");
            if(val instanceof String){
                String loc = (String) val;
                String[] parts = loc.split(",");
                if(parts.length >= 2){
                    location.put("city", parts[0].trim());
                    location.put("country", countryNormalizer.normalize(parts[parts.length - 1]));
                }else{
                    location.put("city", loc.trim());
                }
                provenance.add(ProvenanceEntry.builder()
                        .field("location")
                        .source(src.getSourceName())
                        .method("normalized")
                        .build());
                break;
            }
        }
        return location;
    }

    private List<String> resolveList(List<SourceRecord> sources, String field, List<ProvenanceEntry> provenance) {
        Set<String> result = new LinkedHashSet<>();
        for(SourceRecord src : sources){
            Object val = src.getRawFields().get(field);
            if(val instanceof List){
                ((List<?>) val).forEach(v -> {
                    if(v != null) result.add(v.toString());
                });

                if(!result.isEmpty()){
                    provenance.add(ProvenanceEntry.builder()
                            .field(field)
                            .source(src.getSourceName())
                            .method("collected")
                            .build());
                }
            }else if(val instanceof String && !((String) val).isBlank()){
                result.add((String) val);
            }
        }
        return new ArrayList<>(result);
    }

    private String resolveString(List<SourceRecord> sources, String field, List<ProvenanceEntry> provenance) {
        for (SourceRecord src : sources){
            Object val = src.getRawFields().get(field);
            if(val instanceof String && !((String) val).isBlank()){
                provenance.add(ProvenanceEntry.builder()
                        .field(field)
                        .source(src.getSourceName())
                        .method("direct")
                        .build());
                return (String) val;
            }
        }
        return null;
    }
}
