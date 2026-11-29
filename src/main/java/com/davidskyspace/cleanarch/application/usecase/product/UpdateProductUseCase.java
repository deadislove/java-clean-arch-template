package com.davidskyspace.cleanarch.application.usecase.product;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.application.dto.product.GetProductUseCaseOutput;
import com.davidskyspace.cleanarch.application.dto.product.UpdateProductUseCaseInput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.Product;
import com.davidskyspace.cleanarch.domain.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UpdateProductUseCase {

    private final ProductRepository productRepository;

    public Result<GetProductUseCaseOutput> execute(Long id, UpdateProductUseCaseInput input) {
        Product data = Product.builder()
                .name(input.getName())
                .description(input.getDescription())
                .price(input.getPrice())
                .build();

        Result<Optional<Product>> result = productRepository.updateProduct(id, data);
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        Optional<Product> updated = result.getValue();
        if (updated.isEmpty()) {
            return Result.fail("Product not found: " + id);
        }

        return Result.ok(GetProductUseCaseOutput.fromDomain(updated.get()));
    }
}
