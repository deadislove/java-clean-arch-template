package com.davidskyspace.cleanarch.application.usecase.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.davidskyspace.cleanarch.application.dto.product.CreateProductUseCaseInput;
import com.davidskyspace.cleanarch.application.dto.product.GetProductUseCaseOutput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.Product;
import com.davidskyspace.cleanarch.domain.repository.ProductRepository;

/**
 * Same no-Spring-context pattern as CreateUserUseCaseTest, confirming the
 * four-layer structure repeats cleanly across bounded contexts.
 */
@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock
    private ProductRepository productRepository;

    @Test
    void createsProductAndReturnsOutput() {
        CreateProductUseCase useCase = new CreateProductUseCase(productRepository);
        Product saved = Product.builder()
                .id(1L)
                .name("Widget")
                .description("A widget")
                .price(new BigDecimal("9.99"))
                .build();
        when(productRepository.createProduct(any(Product.class))).thenReturn(Result.ok(saved));

        CreateProductUseCaseInput input = CreateProductUseCaseInput.builder()
                .name("Widget")
                .description("A widget")
                .price(new BigDecimal("9.99"))
                .build();

        Result<GetProductUseCaseOutput> result = useCase.execute(input);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().getName()).isEqualTo("Widget");
        assertThat(result.getValue().getPrice()).isEqualTo(new BigDecimal("9.99"));
    }

    @Test
    void propagatesRepositoryFailure() {
        CreateProductUseCase useCase = new CreateProductUseCase(productRepository);
        when(productRepository.createProduct(any(Product.class))).thenReturn(Result.fail("invalid price"));

        CreateProductUseCaseInput input = CreateProductUseCaseInput.builder()
                .name("Widget")
                .price(new BigDecimal("-1"))
                .build();

        Result<GetProductUseCaseOutput> result = useCase.execute(input);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).containsExactly("invalid price");
    }
}
