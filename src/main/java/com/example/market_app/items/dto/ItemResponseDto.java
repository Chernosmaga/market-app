package com.example.market_app.items.dto;

public record ItemResponseDto(Long id, String title, String description, String imgPath, Long price, Integer count) {
    public ItemResponseDto withImgPath(String imgPath) {
        return new ItemResponseDto(
                this.id,
                this.title,
                this.description,
                imgPath,
                this.price,
                this.count
        );
    }
}
