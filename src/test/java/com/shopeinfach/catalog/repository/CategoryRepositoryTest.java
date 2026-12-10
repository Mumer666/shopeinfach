package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import javax.xml.catalog.Catalog;
import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldGetTopLevelCategories() {

        Category category = new Category();

        category.setName("electronics");
        category.setDescription("all the electronics products will belong here");

        categoryRepository.save(category);

        List<Category> categories = categoryRepository.findByParentIsNull();
        assertThat(categories).hasSize(1);
        assertThat(categories.get(0).getName()).isEqualTo("electronics");

    }

    @Test
    void shouldFindSubcategories() {

        Category electronics = new Category(
                "Electronics", "Electronic products"
        );

        categoryRepository.save(electronics);

        Category smartphones = new Category(
                "Smartphones", "Mobile phones"
        );

        smartphones.setParent(electronics);
        categoryRepository.save(smartphones);

        List<Category> subcategories =
                categoryRepository.findByParent_Id(electronics.getId());

        assertThat(subcategories).hasSize(1);
        assertThat(subcategories.get(0).getName())
                .isEqualTo("Smartphones");
    }
}
