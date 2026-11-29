package ${package}.application.usecase.product;

import java.util.Optional;

import org.springframework.stereotype.Component;

import ${package}.application.dto.product.GetProductUseCaseOutput;
import ${package}.domain.core.Result;
import ${package}.domain.entity.Product;
import ${package}.domain.repository.ProductRepository;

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
