package com.kartik.data_transformer.normalizers;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PhoneNormalizer {
    private final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
    private static final Logger log = LoggerFactory.getLogger(PhoneNormalizer.class);
    public String normalize(String raw, String defaultRegion){
        if(raw == null || raw.isBlank()) return null;

        try {
            Phonenumber.PhoneNumber number = phoneUtil.parse(raw, defaultRegion != null ? defaultRegion.toUpperCase() : "IN");

            if(phoneUtil.isValidNumber(number)){
                return phoneUtil.format(
                        number,
                        PhoneNumberUtil.PhoneNumberFormat.E164
                );
            }
        }catch (NumberParseException e){
            log.warn("Failed to parse phone number '{}' with region {}", raw, defaultRegion, e);
        }
        return null;
    }
}
