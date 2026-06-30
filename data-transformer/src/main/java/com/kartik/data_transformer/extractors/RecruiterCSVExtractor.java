package com.kartik.data_transformer.extractors;

import com.kartik.data_transformer.models.SourceRecord;
import com.opencsv.CSVReader;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

@Component
public class RecruiterCSVExtractor implements SourceExtractor{

    @Override
    public String getSourceName() {
        return "recruiter_csv";
    }

    @Override
    public SourceRecord extract(Object input) throws Exception {
        MultipartFile file = (MultipartFile) input;
        Map<String, Object> fields = new HashMap<>();

        try(CSVReader reader = new CSVReader(
                new InputStreamReader(file.getInputStream())
        )){
            String[] headers = reader.readNext();
            String[] values = reader.readNext();
            if(headers != null && values != null){
                for(int i = 0; i < headers.length; i++){
                    fields.put(headers[i].trim().toLowerCase(), i < values.length ? values[i].trim() : null);
                }
            }
        }
        return SourceRecord.builder()
                .sourceName(getSourceName())
                .rawFields(fields)
                .sourceReliability(0.9)
                .build();
    }

    @Override
    public boolean supports(Object input) {
        return input instanceof MultipartFile && ((MultipartFile) input).getOriginalFilename().endsWith(".csv");
    }
}
