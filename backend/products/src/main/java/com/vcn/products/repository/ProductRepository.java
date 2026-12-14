package com.vcn.products.repository;

import com.vcn.products.model.Product;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = {"photos"})
    List<Product> findByIdIn(List<Long> ids);

    @EntityGraph(attributePaths = {"photos"})
    @NullMarked
    List<Product> findAll();
}
