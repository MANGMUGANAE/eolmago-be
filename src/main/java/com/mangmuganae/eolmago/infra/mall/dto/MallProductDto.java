package com.mangmuganae.eolmago.infra.mall.dto;

import java.util.List;
import lombok.Getter;

@Getter
public class MallProductDto {
  private final String mallName;        // 쇼핑몰 명
  private final String searchUrl;       // 검색 페이지 URL ('더보기'용)
  private final List<Product> products; // 상품 목록 (없으면 null)

  public MallProductDto(String mallName, String searchUrl, List<Product> products) {
    this.mallName = mallName;
    this.searchUrl = searchUrl;
    this.products = products;
  }

  public String getMallName() { return mallName; }
  public String getSearchUrl() { return searchUrl; }
  public List<Product> getProducts() { return products; }

  public static class Product {

    private final String name;  // 상품명
    private final Long price;   // 가격

    public Product(String name, Long price) {
      this.name = name;
      this.price = price;
    }

    public String getName() { return name; }
    public Long getPrice() { return price; }
  }
}
