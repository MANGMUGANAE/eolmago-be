package com.mangmuganae.eolmago.infra.mall;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.infra.httpclient.HttpRequestFetcher;
import com.mangmuganae.eolmago.infra.impersonator.ImpersonatorUtil;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto;
import com.mangmuganae.eolmago.infra.mall.dto.MallProductDto.Product;
import java.awt.image.Kernel;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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


  public List<MallProductDto> searchProduct(DealPost dealPost) {

    Integer basePrice = dealPost.getProductPrice();

    String keyword = dealPost.getProductName();

    // 키워드 핵심 토큰 (숫자 포함 토큰과 1글자 토큰은 제외)
    List<String> tokens = Arrays.stream(keyword.toLowerCase().split("[^0-9a-z가-힣]+"))
        .filter(t -> t.length() >= 2)
        .filter(t -> !t.matches(".*\\d.*"))
        .distinct()
        .toList();

    List<MallProductDto> results = Stream.of(
            searchElevenst(keyword),
            searchLotteOn(keyword),
            searchHimart(keyword),
            searchSsg(keyword),
            searchAliExpress(keyword)
        )
        .filter(Objects::nonNull)
        .toList();

    // 1순위: 키워드 일치도 높은 순
    Comparator<MallProductDto.Product> bySimilarity =
        Comparator.comparingDouble((MallProductDto.Product p) -> relevanceScore(p.getName(), tokens))
            .reversed();

    List<MallProductDto> mallProductDtos = new ArrayList<>();

    for (MallProductDto dto : results) {
      List<MallProductDto.Product> products = dto.getProducts();

      // 검색 결과가 없으면 제외
      if (products == null || products.isEmpty()) {
        continue;
      }

      // 키워드와 관련 없는 상품 제외 (30% 미만)
      List<MallProductDto.Product> relevant = products.stream()
          .filter(p -> relevanceScore(p.getName(), tokens) >= 0.3)
          .toList();

      if (relevant.isEmpty()) {
        continue;
      }

      List<MallProductDto.Product> sorted = (basePrice == null)
          ? relevant.stream()
          .sorted(bySimilarity)
          .limit(3)
          .toList()
          : relevant.stream()
              .filter(p -> p.getPrice() != null)
              // 2순위: 일치도가 같으면 기준가와 가까운 순
              .sorted(bySimilarity.thenComparingLong(p -> Math.abs(p.getPrice() - basePrice)))
              .limit(3)
              .toList();

      // 가격 있는 상품이 하나도 없으면 제외
      if (sorted.isEmpty()) {
        continue;
      }

      mallProductDtos.add(new MallProductDto(
          dto.getMallName(),
          dto.getSearchUrl(),
          sorted
      ));
    }

    return mallProductDtos;
  }

  private double relevanceScore(String title, List<String> tokens) {
    if (title == null) return 0;
    if (tokens.isEmpty()) return 1;

    // 상품명에서 공백, 특수문자 제거 ("멀티 비타민"도 "멀티비타민"과 매칭)
    String normalized = title.toLowerCase().replaceAll("[^0-9a-z가-힣]", "");

    long matched = tokens.stream().filter(normalized::contains).count();
    return (double) matched / tokens.size();
  }


  public MallProductDto searchAliExpress(String keyword) {
    String path = Arrays.stream(keyword.trim().split("\\s+"))
        .map(t -> URLEncoder.encode(t, StandardCharsets.UTF_8))
        .collect(Collectors.joining("-"));
    String searchUrl = "https://ko.aliexpress.com/w/wholesale-" + path + ".html";

    try {
      String html = impersonatorUtil.requestUrl(searchUrl);
      if (html == null) {
        return new MallProductDto("알리익스프레스", searchUrl, null);
      }

      int itemListIdx = html.indexOf("\"itemList\"");
      int contentIdx = itemListIdx < 0 ? -1 : html.indexOf("\"content\"", itemListIdx);
      int arrStart = contentIdx < 0 ? -1 : html.indexOf('[', contentIdx);
      if (arrStart < 0) {
        return new MallProductDto("알리익스프레스", searchUrl, null);
      }

      // content 배열 끝 찾기 (문자열 내부 괄호 무시)
      int depth = 0;
      int arrEnd = -1;
      boolean inStr = false;
      for (int i = arrStart; i < html.length(); i++) {
        char c = html.charAt(i);
        if (inStr) {
          if (c == '\\') i++;
          else if (c == '"') inStr = false;
          continue;
        }
        if (c == '"') inStr = true;
        else if (c == '[' || c == '{') depth++;
        else if (c == ']' || c == '}') {
          if (--depth == 0) {
            arrEnd = i;
            break;
          }
        }
      }
      if (arrEnd < 0) {
        return new MallProductDto("알리익스프레스", searchUrl, null);
      }

      JsonNode items = objectMapper.readTree(html.substring(arrStart, arrEnd + 1));
      Set<String> seen = new HashSet<>();
      List<MallProductDto.Product> products = new ArrayList<>();

      for (JsonNode item : items) {
        if (!"natural".equals(item.path("productType").asText())) continue;

        String productId = item.path("productId").asText(null);
        if (productId == null || !seen.add(productId)) continue;

        String title = item.path("title").path("displayTitle").asText(null);
        if (title == null || title.isBlank()) continue;

        JsonNode prices = item.path("prices");
        JsonNode sale = prices.path("salePrice");
        if (!"KRW".equals(sale.path("currencyCode").asText("KRW"))) continue;

        Long price = sale.path("minPrice").isNumber()
            ? sale.path("minPrice").asLong()
            : prices.path("originalPrice").path("minPrice").isNumber()
                ? prices.path("originalPrice").path("minPrice").asLong()
                : null;

        String link = "https://ko.aliexpress.com/item/" + productId + ".html";
        products.add(new MallProductDto.Product(title, price));
      }

      return new MallProductDto("알리익스프레스", searchUrl, products.isEmpty() ? null : products);
    } catch (Exception e) {
      log.warn("AliExpress search failed. keyword={}", keyword, e);
      return new MallProductDto("알리익스프레스", searchUrl, null);
    }
  }


  public MallProductDto searchSsg(String keyword) {
    String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8).replace("+", "%20");
    String searchUrl = "https://www.ssg.com/search.ssg?query=" + encoded;

    List<MallProductDto.Product> products = new ArrayList<>();

    try {
      String html = impersonatorUtil.requestUrl(searchUrl);

      int tagStart = html.indexOf("<script id=\"__NEXT_DATA__\"");
      if (tagStart < 0) {
        return new MallProductDto("SSG닷컴", searchUrl, null);
      }
      int jsonStart = html.indexOf('>', tagStart) + 1;
      int jsonEnd = html.indexOf("</script>", jsonStart);
      if (jsonStart <= 0 || jsonEnd < 0) {
        return new MallProductDto("SSG닷컴", searchUrl, null);
      }

      JsonNode root = objectMapper.readTree(html.substring(jsonStart, jsonEnd));
      JsonNode queries = root.path("props").path("pageProps")
          .path("dehydratedState").path("queries");

      Set<String> seen = new HashSet<>();

      for (JsonNode query : queries) {
        if (!"fetchSearchItemListArea".equals(query.path("queryKey").path(1).asText())) {
          continue;
        }

        for (JsonNode area : query.path("state").path("data").path("areaList")) {
          if (!"ITEM_UNIT_LIST".equals(area.path("unitType").asText())) {
            continue;
          }

          for (JsonNode item : area.path("dataList")) {
            // 광고 상품 제외 (샘플엔 광고가 없어 미검증)
            if ("Y".equals(item.path("adpay").path("advertYn").asText())) continue;
            if ("Y".equals(item.path("reactingDetail").path("advert_yn").asText())) continue;

            String itemId = item.path("itemId").asText("");
            if (itemId.isEmpty() || !seen.add(itemId)) continue;

            String title = item.path("itemName").asText("");
            if (title.isEmpty()) continue;

            String raw = item.path("priceInfo").path("rawPrimaryPrice").asText("")
                .replaceAll("[^0-9]", "");
            long price = raw.isEmpty() ? 0L : Long.parseLong(raw);
            if (price <= 0) {
              price = item.path("reactingDetail").path("mkt_info")
                  .path("lwst_sellprc").asLong(0);
            }
            if (price <= 0) continue;

            products.add(new MallProductDto.Product(title, price));
          }
        }
        break;
      }
    } catch (Exception e) {
      log.warn("SSG닷컴 검색 실패: keyword={}", keyword, e);
    }

    return new MallProductDto("SSG닷컴", searchUrl, products.isEmpty() ? null : products);
  }


  public MallProductDto searchHimart(String keyword) {
    String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8).replace("+", "%20");

    String apiUrl = "https://www.e-himart.co.kr/app/api/new/display-service/v2/module/nativeTotalSearch"
        + "?dispNo=10014993&conts=5&query=" + encoded + "&correctionYn=N";
    String searchUrl = "https://www.e-himart.co.kr/app/search/totalSearch?query=" + encoded;

    List<MallProductDto.Product> products = new ArrayList<>();

    try {
      String json = impersonatorUtil.requestUrl(apiUrl);
      JsonNode root = objectMapper.readTree(json);

      JsonNode productArray = null;
      Iterator<JsonNode> modules = root.path("moduleMap").elements();
      while (modules.hasNext()) {
        JsonNode module = modules.next();
        if ("HMG_SCH_KWD_01".equals(module.path("meta").path("mdlId").asText())) {
          productArray = module.path("product");
          break;
        }
      }

      if (productArray != null && productArray.isArray()) {
        Set<String> seen = new HashSet<>();

        for (JsonNode item : productArray) {
          JsonNode citrus = item.path("citrusInfo");
          JsonNode ad = item.path("tagList").path("ad");
          if (!(citrus.isNull() || citrus.isMissingNode())) continue;
          if (!(ad.isNull() || ad.isMissingNode())) continue;

          String goodsNo = item.path("goodsNo").asText("");
          if (goodsNo.isEmpty() || !seen.add(goodsNo)) continue;

          String title = item.path("goodsNm").asText("");
          if (title.isEmpty()) continue;

          JsonNode priceInfo = item.path("priceInfo");
          long price = priceInfo.path("dscntSalePrc").asLong(0);
          if (price <= 0) {
            price = priceInfo.path("salePrc").asLong(0);
          }
          if (price <= 0) continue;

          products.add(new MallProductDto.Product(title, price));
        }
      }
    } catch (Exception e) {
      log.warn("하이마트 검색 실패: keyword={}", keyword, e);
    }

    return new MallProductDto("하이마트", searchUrl, products.isEmpty() ? null : products);
  }


  public MallProductDto searchLotteOn(String keyword) {
    String mallName = "롯데ON";
    String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8).replace("+", "%20");
    String searchUrl = "https://www.lotteon.com/csearch/search/search?render=search&platform=pc&q="
        + encoded + "&mallId=1&sort=ranking";

    List<Product> products = new ArrayList<>();
    Set<String> seenIds = new HashSet<>();

    String html = impersonatorUtil.requestUrl(searchUrl);
    if (html != null) {
      int keyIdx = html.indexOf("initialData:");
      int start = keyIdx < 0 ? -1 : html.indexOf('[', keyIdx);

      // initialData 배열의 끝 위치 찾기 (문자열 안의 괄호는 무시)
      int end = -1;
      if (start >= 0) {
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = start; i < html.length(); i++) {
          char c = html.charAt(i);
          if (inString) {
            if (escaped) {
              escaped = false;
            } else if (c == '\\') {
              escaped = true;
            } else if (c == '"') {
              inString = false;
            }
            continue;
          }
          if (c == '"') {
            inString = true;
          } else if (c == '[') {
            depth++;
          } else if (c == ']') {
            depth--;
            if (depth == 0) {
              end = i;
              break;
            }
          }
        }
      }

      if (end > start) {
        try {
          JsonNode items = objectMapper.readTree(html.substring(start, end + 1));

          for (JsonNode item : items) {
            // 광고 제외
            boolean isAd = !item.path("adClickUrl").asText("").isEmpty()
                || !"n".equals(item.path("gaData").path("ad").asText("n"));
            if (isAd) {
              continue;
            }

            String id = item.path("pdId").asText(null);
            String title = item.path("pdName").asText(null);
            String priceText = item.path("priceInfo").path("finalPrice").asText("");
            String digits = priceText.replaceAll("[^0-9]", "");

            if (id == null || title == null || digits.isEmpty()) {
              continue;
            }

            // 같은 상품 중복 제거
            if (seenIds.add(id)) {
              products.add(new MallProductDto.Product(title, Long.parseLong(digits)));
            }
          }
        } catch (JsonProcessingException e) {
          // 파싱 실패 시 상품 없음으로 처리
        }
      }
    }

    return new MallProductDto(mallName, searchUrl, products.isEmpty() ? null : products);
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
