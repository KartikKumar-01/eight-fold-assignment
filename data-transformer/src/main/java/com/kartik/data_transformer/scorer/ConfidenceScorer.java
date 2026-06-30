package com.kartik.data_transformer.scorer;

import com.kartik.data_transformer.models.CanonicalProfile;
import com.kartik.data_transformer.models.SourceRecord;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class ConfidenceScorer {
    public double score(CanonicalProfile profile, List<SourceRecord> sources){
        double total = 0.0;
        int count = 0;

        total += fieldScore(profile.getFullName());
        count++;
        total += listScore(profile.getEmails());
        count++;
        total += listScore(profile.getPhones());
        count++;
        total += listScore(profile.getSkills());
        count++;
        total += fieldScore(profile.getHeadline());
        count++;

        double baseScore = count > 0 ? total / count : 0.0;

        double bonus = Math.min(0.2, sources.size() * 0.05);
        return Math.min(1.0, baseScore + bonus);
    }

    private double listScore(List<?> list) {
        if(list == null || list.isEmpty()) return 0.0;
        return Math.min(1.0, list.size() * 0.5);
    }

    private double fieldScore(Object val) {
        return (val != null && !val.toString().isBlank()) ? 1.0 : 0.0;
    }
}
