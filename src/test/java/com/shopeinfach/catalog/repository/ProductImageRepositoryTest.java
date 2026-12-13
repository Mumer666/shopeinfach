package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.*;
import org.checkerframework.checker.units.qual.A;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProductImageRepositoryTest {

    @Autowired
    private ProductImageRepository productImageRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductVariantRepository productVariantRepository;

    @Autowired
    private BrandRepository brandRepository;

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
    public void shouldAddProductImage() {
        Product product = createProduct();

        ProductImage productImage = new ProductImage(product,null,"https://assets.mmsrg.com/isr/166325/c1/-/ASSET_MP_150416026?x=697&y=523&format=webp&quality=60&sp=yes&strip=yes&trim=yes&ex=697&ey=523&align=center&resizesource&unsharp=0.5x0.5",true,1);
        productImageRepository.save(productImage);
        ProductImage productImage2 = new ProductImage(product,null,"https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTqvDCM2bTQO4muOlhKrOP06DbQCPqZGKpswILnEOXZJg&s=10",true,2);
        productImageRepository.save(productImage2);
        ProductImage productImage3 = new ProductImage(product,null,"https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSyCxzX3CCERMgFTM5Npx6n5yqhuoVDRqft0Yvxsdp1XA&s=10",true,3);
        productImageRepository.save(productImage3);

        List<ProductImage> productImages = productImageRepository.findByProduct_Id(product.getId());
        assertThat(productImages.size()).isEqualTo(3);
        assertThat(productImages.getFirst().getProduct().getName()).isEqualTo("SGS25");
    }

    @Test
    public void shouldAddProductImageOfVariants() {
        Product product = createProduct();
        addProductVariantOfProduct(product);

        List<ProductVariant> productVariantList = productVariantRepository.findAllByProduct_Id(product.getId());

        ProductImage productImage = new ProductImage(product, productVariantList.get(0), "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSyCxzX3CCERMgFTM5Npx6n5yqhuoVDRqft0Yvxsdp1XA&s=10", true, 1);
        productImageRepository.save(productImage);
        ProductImage productImage2 = new ProductImage(product, productVariantList.get(1), "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTqvDCM2bTQO4muOlhKrOP06DbQCPqZGKpswILnEOXZJg&s=10", true, 2);
        productImageRepository.save(productImage2);
        ProductImage productImage3 = new ProductImage(product, productVariantList.get(1), "https://assets.mmsrg.com/isr/166325/c1/-/ASSET_MP_150416026?x=697&y=523&format=webp&quality=60&sp=yes&strip=yes&trim=yes&ex=697&ey=523&align=center&resizesource&unsharp=0.5x0.5", false, 3);
        productImageRepository.save(productImage3);


        List<ProductImage> productImages = productImageRepository.findByProductVariant_Id(productVariantList.get(0).getId());
        assertThat(productImages.size()).isEqualTo(1);
        assertThat(productImages.get(0).getProductVariant().getSku()).isEqualTo("SGS25-BLK-128");

        List<ProductImage> productImages2 = productImageRepository.findByProduct_IdAndPrimaryImageTrue(product.getId());
        assertThat(productImages2.size()).isEqualTo(2);
    }
}
