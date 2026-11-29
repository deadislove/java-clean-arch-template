package com.davidskyspace.cleanarch.application.dto.product;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProductUseCaseInput {
    private String name;
    private String description;
    private BigDecimal price;
}
