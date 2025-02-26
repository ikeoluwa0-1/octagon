package com.coralpay.octoplus.repository;


import com.coralpay.octoplus.model.CardProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CardProductRepository extends JpaRepository<CardProduct, Long> {

    CardProduct findCardProductById(Long id);

    @Query("SELECT c FROM CardProduct c " +
            "WHERE ((:name IS NULL) OR (:name IS NOT NULL AND c.name = :name)) "+
            "AND ((:code IS NULL) OR (:code IS NOT NULL AND c.code = :code)) ")
    Page<CardProduct> searchCardProduct(@Param("name") String name,
                                        @Param("code") String username,
                                        Pageable pageable);

}
