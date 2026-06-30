package com.kartik.data_transformer.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Experience {
    private String company;
    private String title;
    private String start;
    private String end;
    private String summary;
}
