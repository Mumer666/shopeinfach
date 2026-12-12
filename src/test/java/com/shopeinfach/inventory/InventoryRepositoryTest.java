package com.shopeinfach.inventory;

import com.shopeinfach.catalog.entity.Brand;
import com.shopeinfach.catalog.entity.Category;
import com.shopeinfach.catalog.entity.Product;
import com.shopeinfach.catalog.entity.ProductVariant;
import com.shopeinfach.catalog.repository.BrandRepository;
import com.shopeinfach.catalog.repository.CategoryRepository;
import com.shopeinfach.catalog.repository.ProductRepository;
import com.shopeinfach.catalog.repository.ProductVariantRepository;
import com.shopeinfach.inventory.entity.Inventory;
import com.shopeinfach.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class InventoryRepositoryTest {
    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductVariantRepository productVariantRepository;

    @Autowired
    private CategoryRepository categoryRepository;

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
    public void addInventoryToProductVariants() {
        Product product = createProduct();
        addProductVariantOfProduct(product);

        List<ProductVariant> productVariantList = productVariantRepository.findAllByProduct_Id(product.getId());
        assertThat(productVariantList.getFirst()).isNotNull();

        Inventory inventory = new Inventory(productVariantList.getFirst(), 50, 5, 10);
        inventoryRepository.save(inventory);

        assertThat(inventory.getAvailableQuantity()).isEqualTo(50);
    }


    @Test
    public void getAllInventoryWithAvailableQuantityGreaterThanTwenty() {
        Product product = createProduct();
        addProductVariantOfProduct(product);

        List<ProductVariant> productVariantList = productVariantRepository.findAllByProduct_Id(product.getId());
        assertThat(productVariantList.getFirst()).isNotNull();

        Inventory inventory = new Inventory(productVariantList.get(0), 50, 5, 10);
        inventoryRepository.save(inventory);

        Inventory inventory1 = new Inventory(productVariantList.get(1), 10, 5, 10);
        inventoryRepository.save(inventory1);

        Inventory inventory2 = new Inventory(productVariantList.get(2), 150, 5, 10);
        inventoryRepository.save(inventory2);

        List<Inventory> inventoryList = inventoryRepository.findByAvailableQuantityGreaterThanEqual(20);
        assertThat(inventoryList.size()).isEqualTo(2);
    }
}
