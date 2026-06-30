package com.kartik.data_transformer.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CanonicalProfile {
    private String candidateId;
    private String fullName;
    private List<String> emails;
    private List<String> phones;
    private Map<String, String> location;
    private Map<String, List<String>> links;
    private String headline;
    private Integer yearsOfExperience;
    private List<Skill> skills;
    private List<Experience> experience;
    private List<Education> education;
    private List<ProvenanceEntry> provenance;
    private Double overallConfidence;
}
