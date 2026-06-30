package com.kartik.data_transformer.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OutputConfig {
    private List<FieldConfig> fields;
    private boolean includeConfidence;
    private String onMissing;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldConfig{
        private String path;
        private String from;
        private String type;
        private boolean required;
        private String normalize;
    }
}
