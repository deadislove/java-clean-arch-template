package ${package}.application.usecase.product;

import java.util.Optional;

import org.springframework.stereotype.Component;

import ${package}.application.dto.product.GetProductUseCaseOutput;
import ${package}.application.dto.product.UpdateProductUseCaseInput;
import ${package}.domain.core.Result;
import ${package}.domain.entity.Product;
import ${package}.domain.repository.ProductRepository;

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
