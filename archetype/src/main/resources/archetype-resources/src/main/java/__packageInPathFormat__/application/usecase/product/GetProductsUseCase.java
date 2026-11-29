package ${package}.application.usecase.product;

import java.util.List;

import org.springframework.stereotype.Component;

import ${package}.application.dto.product.GetProductUseCaseOutput;
import ${package}.domain.core.Result;
import ${package}.domain.entity.Product;
import ${package}.domain.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GetProductsUseCase {

    private final ProductRepository productRepository;

    public Result<List<GetProductUseCaseOutput>> execute() {
        Result<List<Product>> result = productRepository.getProducts();
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        List<GetProductUseCaseOutput> output = result.getValue().stream()
                .map(GetProductUseCaseOutput::fromDomain)
                .toList();

        return Result.ok(output);
    }
}
