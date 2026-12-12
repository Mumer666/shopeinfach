package com.shopeinfach.catalog.repository;


import com.shopeinfach.catalog.entity.Brand;
import com.shopeinfach.catalog.entity.Category;
import com.shopeinfach.catalog.entity.Product;
import com.shopeinfach.catalog.entity.ProductVariant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProductVariantRepositoryTest {

    @Autowired
    private ProductVariantRepository productVariantRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    private Product createProduct() {
        Category category = categoryRepository.save(new Category("smartphones", "all smartphones will belong to this category"));
        Brand brand = brandRepository.save(new Brand("samsung", "all samsung phones belong to this brand"));
        Product product = new Product("samsung galaxy S25", "samsung latest flagship mobile", category, brand);

        return productRepository.save(product);
    }

    @Test
    public void saveProductVariant() {

        Product product = createProduct();

        ProductVariant productVariant = new ProductVariant(product, "SGS25-BLK-128", new BigDecimal("999.99"));
        ProductVariant savedProductVariant = productVariantRepository.save(productVariant);

        assertThat(savedProductVariant).isNotNull();
        assertThat(savedProductVariant.getSku()).isEqualTo("SGS25-BLK-128");
    }


    @Test
    public void getAllProductVariantOfProduct() {
        Product product = createProduct();

        ProductVariant variant1 = new ProductVariant(product, "SGS25-BLK-128", new BigDecimal("999.99"));
        productVariantRepository.save(variant1);
        ProductVariant variant2 = new ProductVariant(product, "SGS25-BLK-256", new BigDecimal("1222.99"));
        productVariantRepository.save(variant2);
        ProductVariant variant3 = new ProductVariant(product, "SGS25-SLV-512", new BigDecimal("1600.99"));
        productVariantRepository.save(variant3);

        List<ProductVariant> allVarientsList = productVariantRepository.findAllByProduct_Id(product.getId());

        assertThat(allVarientsList).isNotNull();
        assertThat(allVarientsList.size()).isEqualTo(3);
        assertThat(allVarientsList.contains(variant1)).isTrue();
        assertThat(allVarientsList.contains(variant2)).isTrue();
        assertThat(allVarientsList.contains(variant3)).isTrue();
        assertThat(allVarientsList.get(0).getSku()).isEqualTo("SGS25-BLK-128");
        assertThat(allVarientsList.get(1).getSku()).isEqualTo("SGS25-BLK-256");
        assertThat(allVarientsList.get(2).getSku()).isEqualTo("SGS25-SLV-512");

    }
}
