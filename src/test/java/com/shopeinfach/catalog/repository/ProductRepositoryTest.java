package com.shopeinfach.catalog.repository;


import com.shopeinfach.catalog.entity.Brand;
import com.shopeinfach.catalog.entity.Category;
import com.shopeinfach.catalog.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    public void shouldSaveProduct() {

        Category category = categoryRepository.save(new Category("smartphone","every smartphone belongs to this category"));
        Brand brand = brandRepository.save(new Brand("apple","all apple phones"));
        Product product = new Product("iPhone 18", "new brand new iphone", category, brand);
        Product savedProduct = productRepository.save(product);
        assertThat(savedProduct.getId()).isNotNull();
        assertThat(productRepository.findById(savedProduct.getId())).isPresent();
    }


    @Test
    public void shouldFindProductByCategory() {

        Category category = categoryRepository.save(new Category("smartphone","every smartphone belongs to this category"));
        Brand brand = brandRepository.save(new Brand("apple","all apple phones"));
        Product product = new Product("iPhone 18", "new brand new iphone", category, brand);
        productRepository.save(product);

        List<Product> products = productRepository.findByCategory_Id(category.getId());

        assertThat(products.size()).isEqualTo(1);
        assertThat(products.getFirst()).isEqualTo(product);

    }
}
