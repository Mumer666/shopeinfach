package com.shopeinfach.catalog.repository;

import com.shopeinfach.catalog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category,Long> {

    List<Category> findByNameIgnoreCase(String name);
    List<Category> findByParent_Id(Long parentId);
    List<Category> findByParentIsNull();
}
