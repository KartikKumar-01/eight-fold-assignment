package com.kartik.data_transformer.pipeline;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kartik.data_transformer.extractors.SourceExtractor;
import com.kartik.data_transformer.merger.CandidateMerger;
import com.kartik.data_transformer.models.CanonicalProfile;
import com.kartik.data_transformer.models.OutputConfig;
import com.kartik.data_transformer.models.SourceRecord;
import com.kartik.data_transformer.projection.OutputProjector;
import com.kartik.data_transformer.scorer.ConfidenceScorer;
import com.kartik.data_transformer.validator.SchemaValidator;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TransformerPipeline {
    private final List<SourceExtractor> extractors;
    private final CandidateMerger merger;
    private final ConfidenceScorer scorer;
    private final OutputProjector projector;
    private final SchemaValidator validator;

    public Map<String, Object> run(
            List<Object> inputs,
            OutputConfig config
    ) throws Exception{
        List< SourceRecord> records = new ArrayList<>();
        for(Object input : inputs){
            for(SourceExtractor extractor : extractors){
                if(extractor.supports(input)){
                    try {
                        records.add(extractor.extract(input));
                    }catch (Exception e){
                        System.err.println("Extraction failed for " + extractor.getSourceName() + ": " + e.getMessage());
                    }
                    break;
                }
            }
        }

        if(records.isEmpty()){
            throw new RuntimeException("No sources could be extracted.");
        }

        CanonicalProfile profile = merger.merge(records);
        double confidence = scorer.score(profile, records);

        profile.setOverallConfidence(confidence);

        Map<String, Object> output = projector.project(profile, config);

        List<String> errors = validator.validate(output, config);
        if(!errors.isEmpty()){
            throw new ValidationException("Schema validation failed: " + String.join(", ", errors));
        }
        return output;
    }
}
