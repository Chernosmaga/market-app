package com.example.market_app.items.repository;

import com.example.market_app.items.model.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    @Query("select i from Item i " +
            "where i.description like concat('%', :search, '%') or i.title like concat('%', :search, '%')")
    Page<Item> searchItems(@Param("search") String search, Pageable pageable);
}
