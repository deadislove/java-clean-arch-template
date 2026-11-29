package com.davidskyspace.cleanarch.application.usecase.product;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.application.dto.product.GetProductUseCaseOutput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.Product;
import com.davidskyspace.cleanarch.domain.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GetProductUseCase {

    private final ProductRepository productRepository;

    public Result<GetProductUseCaseOutput> execute(Long id) {
        Result<Optional<Product>> result = productRepository.findProductById(id);
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        Optional<Product> product = result.getValue();
        if (product.isEmpty()) {
            return Result.fail("Product not found: " + id);
        }

        return Result.ok(GetProductUseCaseOutput.fromDomain(product.get()));
    }
}
