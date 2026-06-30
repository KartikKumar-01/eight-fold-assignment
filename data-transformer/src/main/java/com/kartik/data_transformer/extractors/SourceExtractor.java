package com.kartik.data_transformer.extractors;

import com.kartik.data_transformer.models.SourceRecord;

public interface SourceExtractor {
    String getSourceName();
    SourceRecord extract(Object input) throws Exception;
    boolean supports(Object input);
}
