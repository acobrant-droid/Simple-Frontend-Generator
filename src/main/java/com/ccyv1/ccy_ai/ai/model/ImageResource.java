package com.ccyv1.ccy_ai.ai.model;

import com.ccyv1.ccy_ai.ai.model.enums.ImageCategoryEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageResource implements Serializable {

    private ImageCategoryEnum category;

    private String description;

    private String url;

    private static final long serialVersionUID = 1L;
}
