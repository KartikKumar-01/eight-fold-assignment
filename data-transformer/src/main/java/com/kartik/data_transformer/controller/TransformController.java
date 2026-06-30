package com.kartik.data_transformer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kartik.data_transformer.models.OutputConfig;
import com.kartik.data_transformer.pipeline.TransformerPipeline;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/transform")
@RequiredArgsConstructor
public class TransformController {
    private final TransformerPipeline pipeline;

    private final ObjectMapper objectMapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> transform(
            @RequestPart(value = "csv", required = false) MultipartFile csv,
            @RequestPart(value = "resume", required = false) MultipartFile resume,
            @RequestPart(value = "github_url", required = false) String githubUrl,
            @RequestPart(value = "linkedin_url", required = false) String linkedinUrl,
            @RequestPart(value = "config", required = false) String configJson
    ){
        try{
            List<Object> inputs = new ArrayList<>();
            if(csv != null) inputs.add(csv);
            if(resume != null) inputs.add(resume);
            if(githubUrl != null) inputs.add(githubUrl);
            if(linkedinUrl != null) inputs.add(linkedinUrl);

            OutputConfig config = configJson != null ? objectMapper.readValue(configJson, OutputConfig.class) : defaultConfig();
            Map<String, Object> result = pipeline.run(inputs, config);
            return ResponseEntity.ok(result);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private OutputConfig defaultConfig(){
        List<OutputConfig.FieldConfig> fields = List.of(
                field("full_name", "fullName", "string", true, null),
                field("emails", "emails", "string[]", false, null),
                field("phones", "phones", "string[]", false, null),
                field("location", "location", "object", false, null),
                field("headline", "headline", "string", false, null),
                field("skills", "skills", "object[]", false, null),
                field("experience", "experience", "object[]", false, null),
                field("education", "education", "object[]", false, null),
                field("provenance", "provenance", "object[]", false, null)
        );
        OutputConfig config = new OutputConfig();
        config.setFields(fields);
        config.setIncludeConfidence(true);
        config.setOnMissing("null");
        return config;
    }

    private OutputConfig.FieldConfig field(
            String path,
            String from,
            String type,
            boolean required,
            String normalize
    ) {
        OutputConfig.FieldConfig fc = new OutputConfig.FieldConfig();
        fc.setPath(path);
        fc.setFrom(from);
        fc.setType(type);
        fc.setRequired(required);
        fc.setNormalize(normalize);
        return fc;
    }
}
