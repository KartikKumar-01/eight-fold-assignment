package com.kartik.data_transformer.normalizers;

import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAccessor;
import java.util.List;

@Component
public class DateNormalizer {
    private static final List<DateTimeFormatter> FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("MM/yyyy"),
            DateTimeFormatter.ofPattern("MMM yyyy"),
            DateTimeFormatter.ofPattern("MMMM yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM"),
            DateTimeFormatter.ofPattern("yyyy")
    );

    public String normalize(String raw){
        if(raw == null || raw.isBlank()) return null;
        if(raw.equalsIgnoreCase("present") || raw.equalsIgnoreCase("current")) return "present";

        for(DateTimeFormatter fmt : FORMATTERS){
            try{
                TemporalAccessor ta = fmt.parse(raw.trim());

                int year = ta.get(ChronoField.YEAR);
                int month = ta.isSupported(ChronoField.MONTH_OF_YEAR) ?
                        ta.get(ChronoField.MONTH_OF_YEAR) : 1;

                return String.format("%04d-%02d", year, month);
            }catch (Exception ignored){}
        }
        return null;
    }
}
