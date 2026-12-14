package com.shopeinfach.catalog.repository;


import com.shopeinfach.catalog.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class VariantAttributeRepositoryTest {

    @Autowired
    private VariantAttributeRepository variantAttributeRepository;

    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private BrandRepository brandRepository;
    @Autowired
    private ProductVariantRepository productVariantRepository;

    private Product createProduct() {

        Category category = categoryRepository.save(new Category("smartphones", "all smartphones belong to this category"));
        Brand brand = brandRepository.save(new Brand("samsung", "all samsung phones belong to this brand"));
        Product product = new Product("SGS25","samsung latest flagship mobile", category, brand);
        return productRepository.save(product);
    }

    private void addProductVariantOfProduct(Product product) {

        ProductVariant variant1 = new ProductVariant(product, "SGS25-BLK-128", new BigDecimal("999.99"));
        productVariantRepository.save(variant1);
        ProductVariant variant2 = new ProductVariant(product, "SGS25-BLK-256", new BigDecimal("1222.99"));
        productVariantRepository.save(variant2);
        ProductVariant variant3 = new ProductVariant(product, "SGS25-SLV-512", new BigDecimal("1600.99"));
        productVariantRepository.save(variant3);

    }

    @Test
    public void addVariantAttributes(){

        Product product = createProduct();
        addProductVariantOfProduct(product);

        List<ProductVariant> productVariants = productVariantRepository.findAllByProduct_Id(product.getId());
        assertThat(productVariants).isNotNull();
        assertThat(productVariants.getFirst()).isNotNull();
        Long productVariantId = productVariants.getFirst().getId();

        VariantAttribute variantAttribute1 = new VariantAttribute(productVariants.getFirst(), "Colour", "black");
        VariantAttribute variantAttribute2 = new VariantAttribute(productVariants.getFirst(), "RAM", "12GB");
        VariantAttribute variantAttribute3 = new VariantAttribute(productVariants.getFirst(), "Camera", "100px");
        variantAttributeRepository.save(variantAttribute1);
        variantAttributeRepository.save(variantAttribute2);
        variantAttributeRepository.save(variantAttribute3);

        List<VariantAttribute> listVariantAttributes = variantAttributeRepository.findByProductVariant_Id(productVariantId);
        assertThat(listVariantAttributes).isNotNull();
        assertThat(listVariantAttributes.size()).isEqualTo(3);
        assertThat(listVariantAttributes.getFirst().getProductVariant().getProduct().getName()).isEqualTo("SGS25");
    }

}
