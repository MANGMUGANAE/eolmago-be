package com.mangmuganae.eolmago.infra.mall;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mangmuganae.eolmago.infra.httpclient.HttpRequestFetcher;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto.Product;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MallSearchClient {
  
  private final HttpRequestFetcher httpRequestFetcher;
  private final ObjectMapper objectMapper;

  public MallProductDto searchCoupang(String keyword) {
    String mallName = "쿠팡";
    String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
    String searchUrl = "https://www.coupang.com/np/search?q=" + encoded;

    List<MallProductDto.Product> products = new ArrayList<>();
    Set<String> seenIds = new HashSet<>();

    String body = httpRequestFetcher.fetch(searchUrl);
    if (body != null) {
      Document doc = Jsoup.parse(body);

      for (Element item : doc.select("ul#product-list > li[class^=ProductUnit_productUnit]")) {
        // 광고 제외
        Element link = item.selectFirst("a[href]");
        boolean isAd = (link != null && link.attr("href").contains("sourceType=srp_product_ads"))
            || item.selectFirst("span:matchesOwn(^광고$)") != null;
        if (isAd) {
          continue;
        }

        String id = item.attr("data-id");
        Element nameEl = item.selectFirst("div[class^=ProductUnit_productName]");
        Element priceEl = item.selectFirst("div[class^=PriceArea_priceArea] div.fw-font-bold > span");
        if (id.isEmpty() || nameEl == null || priceEl == null) {
          continue;
        }

        String digits = priceEl.text().replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
          continue;
        }

        // 같은 상품 중복 제거
        if (seenIds.add(id)) {
          products.add(new MallProductDto.Product(nameEl.text(), Long.parseLong(digits)));
        }
      }
    }

    return new MallProductDto(mallName, searchUrl, products.isEmpty() ? null : products);
  }
  
  
  public MallProductDto searchElevenst(String keyword) {
    String mallName = "11번가";
    String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
    String apiUrl = "https://apis.11st.co.kr/search/api/tab?tabId=TOTAL_SEARCH&partial=true&kwd=" + encoded;
    String searchUrl = "https://search.11st.co.kr/pc/total-search?kwd=" + encoded;

    List<Product> products = new ArrayList<>();
    Set<String> seenIds = new HashSet<>();

    String body = httpRequestFetcher.fetch(apiUrl);
    if (body != null) {
      try {
        JsonNode root = objectMapper.readTree(body);

        for (JsonNode group : root.path("data")) {
          if (!"list".equals(group.path("groupName").asText())) {
            continue;
          }

          for (JsonNode item : group.path("items")) {
            // 광고 제외
            boolean isAd = item.path("adProduct").asBoolean(false)
                || "ADDITIONAL_FOCUS".equals(item.path("listType").asText())
                || item.path("linkUrl").asText().contains("adoffice.11st.co.kr");
            if (isAd) {
              continue;
            }

            String id = item.path("id").asText(null);
            String title = item.path("title").asText(null);
            if (id == null || title == null || !item.hasNonNull("finalPrc")) {
              continue;
            }

            // 같은 상품 중복 제거
            if (seenIds.add(id)) {
              products.add(new MallProductDto.Product(title, item.path("finalPrc").asLong()));
            }
          }
        }
      } catch (JsonProcessingException e) {
        // 파싱 실패 시 상품 없음으로 처리
      }
    }

    return new MallProductDto(mallName, searchUrl, products.isEmpty() ? null : products);
  }

}
