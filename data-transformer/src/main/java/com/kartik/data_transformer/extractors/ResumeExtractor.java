package com.kartik.data_transformer.extractors;

import com.kartik.data_transformer.models.SourceRecord;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ResumeExtractor implements SourceExtractor{

    @Override
    public String getSourceName() {
        return "resume";
    }

    @Override
    public SourceRecord extract(Object input) throws Exception {
        MultipartFile file = (MultipartFile) input;
        String text = extractText(file);

        Map<String, Object> fields = new HashMap<>();
        fields.put("raw_text", text);
        fields.put("emails", extractEmails(text));
        fields.put("phones", extractPhones(text));
        fields.put("full_name", extractName(text));

        return SourceRecord.builder()
                .sourceName(getSourceName())
                .rawFields(fields)
                .sourceReliability(0.7)
                .build();
    }

    @Override
    public boolean supports(Object input) {
        if(!(input instanceof MultipartFile)) return false;
        String name = ((MultipartFile) input).getOriginalFilename();
        return name.endsWith(".pdf");
    }

    private String extractText(MultipartFile file) throws Exception{
        String filename = file.getOriginalFilename();
         try(PDDocument doc = Loader.loadPDF(file.getBytes())) {
             PDFTextStripper stripper = new PDFTextStripper();
             return stripper.getText(doc);
         }
    }
    private List<String> extractEmails(String text){
        Pattern p = Pattern.compile(
                "[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}"
        );
        Matcher m = p.matcher(text);
        List<String> emails = new ArrayList<>();
        while (m.find()) emails.add(m.group());
        return emails;
    }
    private List<String> extractPhones(String text){
        Pattern p = Pattern.compile(
                "\\+?[\\d\\s\\-().]{7,20}"
        );
        Matcher m = p.matcher(text);
        List<String> phones = new ArrayList<>();

        while (m.find()) phones.add(m.group());
        return phones;
    }
    private String extractName(String text){
        String[] lines = text.split("\\n");
        for(String line : lines){
            line = line.trim();
            if(!line.isEmpty() && line.length() < 60 && !line.contains("@")){
                return line;
            }
        }
        return null;
    }
}
