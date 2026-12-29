package com.example.market_app.items.repository;

import com.example.market_app.items.model.Item;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ItemRepository extends R2dbcRepository<Item, Long> {
    Flux<Item> findByDescriptionContainingIgnoreCaseOrTitleContainingIgnoreCase(
            String descriptionSearch,
            String titleSearch,
            Pageable pageable
    );

    Mono<Long> countByDescriptionContainingIgnoreCaseOrTitleContainingIgnoreCase(
            String descriptionSearch,
            String titleSearch
    );
}
