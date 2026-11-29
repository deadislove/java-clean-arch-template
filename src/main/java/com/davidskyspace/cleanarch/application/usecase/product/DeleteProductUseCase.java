package com.davidskyspace.cleanarch.application.usecase.product;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DeleteProductUseCase {

    private final ProductRepository productRepository;

    public Result<Boolean> execute(Long id) {
        Result<Boolean> result = productRepository.deleteProduct(id);
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        if (!result.getValue()) {
            return Result.fail("Product not found: " + id);
        }

        return Result.ok(true);
    }
}
