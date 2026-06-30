package com.kartik.data_transformer.validator;

import com.kartik.data_transformer.models.OutputConfig;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class SchemaValidator {
    public List<String> validate(Map<String, Object> output, OutputConfig config){
        List<String> errors = new ArrayList<>();
        for(OutputConfig.FieldConfig fc : config.getFields()){
            if(!fc.isRequired()) continue;

            Object val = output.get(fc.getPath());
            if(val == null){
                errors.add("Required field missing: " + fc.getPath());
            }else if("string".equals(fc.getType()) && val.toString().isBlank()){
                errors.add("Required string field is blank: " + fc.getPath());
            }
        }
        return errors;
    }
}
