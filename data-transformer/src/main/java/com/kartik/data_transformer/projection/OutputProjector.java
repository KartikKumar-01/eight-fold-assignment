package com.kartik.data_transformer.projection;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kartik.data_transformer.models.CanonicalProfile;
import com.kartik.data_transformer.models.OutputConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OutputProjector {
    private final ObjectMapper mapper;

    public Map<String, Object> project(
            CanonicalProfile profile,
            OutputConfig config
    ){
        Map<String, Object> canonical = mapper.convertValue(profile, new TypeReference<Map<String, Object>>() {});

        Map<String, Object> output = new LinkedHashMap<>();

        for(OutputConfig.FieldConfig fc : config.getFields()){
            String sourcePath = fc.getFrom() != null ? fc.getFrom() : fc.getPath();

            Object value = getNestedValue(canonical, sourcePath);
            value = applyNormalization(value, fc.getNormalize());

            if(value == null){
                switch (config.getOnMissing()){
                    case "omit" -> {continue;}
                    case "error" -> throw new RuntimeException(
                            "Required field missing: " + fc.getPath()
                    );
                    default -> value = null;
                }
            }

            value = coerce(value, fc.getType());
            setNestedValue(output, fc.getPath(), value);
        }
        if(config.isIncludeConfidence()){
            output.put("overall_confidence", profile.getOverallConfidence());
        }
        return output;
    }

    private void setNestedValue(Map<String, Object> map, String path, Object value) {
        String[] parts = path.split("\\.");
        Map<String, Object> current = map;

        for(int i = 0; i < parts.length - 1; i++){
            current.computeIfAbsent(parts[i], k -> new LinkedHashMap<>());
            current = (Map<String, Object>) current.get(parts[i]);
        }
        current.put(parts[parts.length - 1], value);
    }

    private Object coerce(Object value, String type) {
        if (value == null || type == null) return value;
        return switch (type.toLowerCase()){
            case "string" -> value.toString();
            case "number" -> value instanceof Number ? value : Double.parseDouble(value.toString());
            case "string[]" -> value instanceof List ? value : List.of(value.toString());
            default -> value;
        };
    }

    private Object applyNormalization(Object value, String normalize) {
        if (normalize == null || value == null) return value;
        return switch (normalize.toUpperCase()){
            case "UPPERCASE" -> value.toString().toUpperCase();
            case "LOWERCASE" -> value.toString().toLowerCase();
            default -> value;
        };
    }

    private Object getNestedValue(Map<String, Object> map, String path) {
        String[] parts = path.split("\\.");
        Object current = map;
        for(int i = 0; i < parts.length; i++){
            String part = parts[i];
            if(!(current instanceof Map<?,?> currentMap)) return null;

            if(part.endsWith("[]")){
                String key = part.substring(0, part.indexOf('['));
                Object listObj = currentMap.get(key);
                if(i == parts.length - 1) return listObj;

                if(!(listObj instanceof List<?> list)) return null;

                String nextPart = parts[++i];
                List<Object> result = new ArrayList<>();
                for(Object item: list){
                    if(item instanceof Map<?,?> m){
                        result.add(m.get(nextPart));
                    }else {
                        result.add(null);
                    }
                }
                return result;
            }else if(part.contains("[")){
                String key = part.substring(0, part.indexOf('['));
                Object listObj = currentMap.get(key);
                if (!(listObj instanceof List<?> list)) return null;

                try {
                    int idx = Integer.parseInt(part.replaceAll(".*\\[(\\d+)\\]", "$1"));
                    current = (idx >= 0 && idx < list.size()) ? list.get(idx) : null;
                } catch (NumberFormatException e) {
                    return null;
                }
            }else {
                current = currentMap.get(part);
            }
        }
        return current;
    }
}
