package com.mangmuganae.eolmago.domain.dealpost.dto;

import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DealPostMarketPriceResponse {

  private String productName;
  private Integer productPrice;
  private List<MallProductDto> mallProducts;

  @Builder
  private DealPostMarketPriceResponse(String productName, Integer productPrice, List<MallProductDto> mallProducts) {
    this.productName = productName;
    this.productPrice = productPrice;
    this.mallProducts = mallProducts;
  }

  public static DealPostMarketPriceResponse createByDealPostAndMallProducts(DealPost dealPost, List<MallProductDto> mallProducts) {

    return DealPostMarketPriceResponse.builder()
        .productName(dealPost.getProductName())
        .productPrice(dealPost.getProductPrice())
        .mallProducts(mallProducts)
        .build();

  }

}
