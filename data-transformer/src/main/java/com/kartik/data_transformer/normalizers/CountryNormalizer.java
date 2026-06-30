package com.kartik.data_transformer.normalizers;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CountryNormalizer {
    private static final Map<String, String> COUNTRY_MAP = Map.of(
            "india", "IN",
            "united states", "US",
            "usa", "US",
            "united kingdom", "GB",
            "uk", "GB",
            "canada", "CA",
            "germany", "DE",
            "france", "FR"
    );

    public String normalize(String raw){
        if(raw == null) return null;
        String lower = raw.trim().toLowerCase();
        return COUNTRY_MAP.getOrDefault(lower, raw.toUpperCase());
    }
}
