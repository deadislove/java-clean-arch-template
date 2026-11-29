package ${package}.application.dto.product;

import java.math.BigDecimal;

import ${package}.domain.entity.Product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetProductUseCaseOutput {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;

    public static GetProductUseCaseOutput fromDomain(Product product) {
        return GetProductUseCaseOutput.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .build();
    }
}
