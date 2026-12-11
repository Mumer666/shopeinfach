package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.Brand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;


import java.util.List;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class BrandRepositoryTest {

    @Autowired
    private BrandRepository brandRepository;

    @Test
    public void findByName()
    {
        Brand brand = new Brand("apple", "all the apple products will belong to this brand");

        brandRepository.save(brand);

        List<Brand> brandList = brandRepository.findByNameIgnoreCase("apple");

        assertThat(brandList).hasSize(1);
        assertThat(brandList.get(0).getName()).isEqualTo("apple");

    }
}
