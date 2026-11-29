package com.davidskyspace.cleanarch.application.usecase.product;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.application.dto.product.CreateProductUseCaseInput;
import com.davidskyspace.cleanarch.application.dto.product.GetProductUseCaseOutput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.Product;
import com.davidskyspace.cleanarch.domain.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CreateProductUseCase {

    private final ProductRepository productRepository;

    public Result<GetProductUseCaseOutput> execute(CreateProductUseCaseInput input) {
        Product product = Product.builder()
                .name(input.getName())
                .description(input.getDescription())
                .price(input.getPrice())
                .build();

        Result<Product> result = productRepository.createProduct(product);
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        return Result.ok(GetProductUseCaseOutput.fromDomain(result.getValue()));
    }
}
