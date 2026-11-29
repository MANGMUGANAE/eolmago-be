package com.mangmuganae.eolmago.infra.mall;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.infra.httpclient.HttpRequestFetcher;
import com.mangmuganae.eolmago.infra.impersonator.ImpersonatorUtil;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto.Product;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MallSearchClient {

  private final HttpRequestFetcher httpRequestFetcher;
  private final ObjectMapper objectMapper;
  private final ImpersonatorUtil impersonatorUtil;


  private void collectItemCards(JsonNode node, List<JsonNode> out) {
    if (node.isObject()) {
      if ("ItemCardGeneral".equals(node.path("designName").asText())) {
        out.add(node);
        return;
      }
      node.forEach(child -> collectItemCards(child, out));
    } else if (node.isArray()) {
      node.forEach(child -> collectItemCards(child, out));
    }
  }

  public List<MallProductDto> searchProduct(String keyword, DealPost dealPost) {

    Integer basePrice = dealPost.getProductPrice();

    List<MallProductDto> results = List.of(
        searchElevenst(keyword),
        searchAuction(keyword)
    );

    List<MallProductDto> mallProductDtos = new ArrayList<>();

    for (MallProductDto dto : results) {
      List<MallProductDto.Product> products = dto.getProducts();

      // 상품이 없거나 기준가가 없으면 그대로 추가
      if (products == null || basePrice == null) {
        mallProductDtos.add(dto);
        continue;
      }

      List<MallProductDto.Product> sorted = products.stream()
          .filter(p -> p.getPrice() != null)
          .sorted(Comparator.comparingLong(p -> Math.abs(p.getPrice() - basePrice)))
          .limit(5)
          .toList();

      mallProductDtos.add(new MallProductDto(
          dto.getMallName(),
          dto.getSearchUrl(),
          sorted.isEmpty() ? null : sorted
      ));
    }

    return mallProductDtos;
  }

  public MallProductDto searchAuction(String keyword) {
    String mallName = "옥션";
    String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
    String encKeyword = URLEncoder.encode(encoded.replace("+", "%20"), StandardCharsets.UTF_8);
    String searchUrl = "https://www.auction.co.kr/n/search?keyword=" + encoded
        + "&itemno=&nickname=&encKeyword=" + encKeyword
        + "&arraycategory=&frm=&dom=auction&isSuggestion=No&retry=";

    List<Product> products = new ArrayList<>();
    Set<String> seenIds = new HashSet<>();

    String html = impersonatorUtil.requestUrl(searchUrl);
    if (html != null) {
      String startTag = "<script id=\"__NEXT_DATA__\" type=\"application/json\">";
      int start = html.indexOf(startTag);
      int end = start < 0 ? -1 : html.indexOf("</script>", start);

      if (start >= 0 && end > start) {
        try {
          JsonNode root = objectMapper.readTree(html.substring(start + startTag.length(), end));
          JsonNode modules = root.path("props").path("pageProps").path("initialStates")
              .path("curatorData").path("regionsData").path("content").path("modules");

          for (JsonNode module : modules) {
            for (JsonNode row : module.path("rows")) {
              // 일반 상품 카드만
              if (!"ItemCardGeneral".equals(row.path("designName").asText())) {
                continue;
              }

              JsonNode vm = row.path("viewModel");

              // 광고 제외
              String tierName = vm.path("title").path("tierName").asText("");
              boolean isAd = (!tierName.isEmpty() && !"General".equals(tierName))
                  || vm.path("item").path("link").asText().contains("adoffice");
              if (isAd) {
                continue;
              }

              String id = vm.path("itemNo").asText(null);
              String title = vm.path("item").path("text").asText(null);

              // 할인가 우선, 없으면 판매가
              JsonNode priceNode = vm.path("price");
              String priceText = priceNode.hasNonNull("couponDiscountedBinPrice")
                  ? priceNode.path("couponDiscountedBinPrice").asText()
                  : priceNode.path("binPrice").asText("");
              String digits = priceText.replaceAll("[^0-9]", "");

              if (id == null || title == null || digits.isEmpty()) {
                continue;
              }

              // 같은 상품 중복 제거
              if (seenIds.add(id)) {
                products.add(new MallProductDto.Product(title, Long.parseLong(digits)));
              }
            }
          }
        } catch (JsonProcessingException e) {
          // 파싱 실패 시 상품 없음으로 처리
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
