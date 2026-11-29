package com.davidskyspace.cleanarch.domain.repository;

import java.util.List;
import java.util.Optional;

import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.Product;

/**
 * Defined in the domain layer; implemented by an adapter in infrastructure.
 */
public interface ProductRepository {

    Result<List<Product>> getProducts();

    Result<Optional<Product>> findProductById(Long id);

    Result<Product> createProduct(Product data);

    Result<Optional<Product>> updateProduct(Long id, Product data);

    Result<Boolean> deleteProduct(Long id);
}
