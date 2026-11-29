package ${package}.application.usecase.product;

import org.springframework.stereotype.Component;

import ${package}.application.dto.product.CreateProductUseCaseInput;
import ${package}.application.dto.product.GetProductUseCaseOutput;
import ${package}.domain.core.Result;
import ${package}.domain.entity.Product;
import ${package}.domain.repository.ProductRepository;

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
