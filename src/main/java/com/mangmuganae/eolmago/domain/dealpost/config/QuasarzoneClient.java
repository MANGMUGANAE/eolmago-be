package com.mangmuganae.eolmago.domain.dealpost.config;

import com.mangmuganae.eolmago.infra.httpclient.HttpRequestFetcher;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

/**
 * 퀘이사존 핫딜 게시판을 프록시 API 를 통해 조회하고 HTML 을 파싱합니다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QuasarzoneClient {

  private static final String PROXY_URL = "https://pl-official.site/training/api/url?url=";
  private static final String LIST_URL = "https://quasarzone.com/bbs/qb_saleinfo?page=1";
  private static final String VIEW_URL = "https://quasarzone.com/bbs/qb_saleinfo/views/";

  /** 본문 이미지는 핫딜 글 업로드 제한과 같은 10 장까지만 가져옵니다. */
  private static final int MAX_IMAGE_COUNT = 10;

  /** 구매 링크는 goToLink('base64') 형태의 javascript 호출에 숨겨져 있습니다. */
  private static final Pattern PURCHASE_LINK_PATTERN =
      Pattern.compile("goToLink\\(\\s*'([^']+)'");

  private final HttpRequestFetcher httpRequestFetcher;

  /**
   * 핫딜 목록 1 페이지를 과거순으로 반환합니다. 파트너 핫딜(광고)은 글 번호가 없어 자동으로 제외됩니다.
   */
  public List<QuasarzoneListItemDto> fetchLatestList() {

    String html = request(LIST_URL);

    if (html == null) {
      log.warn("퀘이사존 핫딜 목록 조회 실패");
      return List.of();
    }

    List<QuasarzoneListItemDto> items = new ArrayList<>();
    Set<String> sourceIds = new LinkedHashSet<>();

    for (Element row : Jsoup.parse(html).select("div.v2-list-row[data-qc-id]")) {

      String sourceId = row.attr("data-qc-id").trim();
      Element titleLink = row.selectFirst("a.subject-link");

      if (sourceId.isEmpty() || titleLink == null || !sourceIds.add(sourceId)) {
        continue;
      }

      String productName = productNameOf(titleLink.text().trim());

      if (productName.isBlank()) {
        continue;
      }

      Element badge = row.selectFirst("span.v2-badge");

      items.add(new QuasarzoneListItemDto(
          sourceId,
          productName,
          badge == null ? null : badge.text().trim(),
          row.hasClass("is-done")
      ));
    }

    // 목록은 최신순이므로 등록 순서를 맞추기 위해 뒤집습니다.
    Collections.reverse(items);

    return items;
  }

  /**
   * 목록에서 고른 글의 상세 페이지를 조회해 등록에 필요한 값만 추려냅니다. 댓글은 수집하지 않습니다.
   */
  public QuasarzoneDealPostDto fetchDealPost(QuasarzoneListItemDto item) {

    String html = request(VIEW_URL + item.sourceId());

    if (html == null) {
      log.warn("퀘이사존 핫딜 상세 조회 실패. sourceId={}", item.sourceId());
      return null;
    }

    Document document = Jsoup.parse(html);
    String contentHtml = contentHtmlOf(document);

    return new QuasarzoneDealPostDto(
        item.sourceId(),
        item.productName(),
        item.categoryName(),
        infoValueOf(document, "판매처"),
        priceOf(infoValueOf(document, "가격")),
        purchaseLinkOf(document),
        contentTextOf(contentHtml),
        imageUrlsOf(contentHtml),
        item.ended()
    );
  }

  private String request(String targetUrl) {

    return httpRequestFetcher.fetch(
        PROXY_URL + URLEncoder.encode(targetUrl, StandardCharsets.UTF_8)
    );
  }

  /**
   * 제목 맨 앞의 판매처 대괄호를 떼어내 상품명으로 사용합니다. (예: [기타] 상품명 -> 상품명)
   */
  private String productNameOf(String title) {

    if (title.startsWith("[")) {
      int closed = title.indexOf(']');

      if (closed > 0 && closed < title.length() - 1) {
        return title.substring(closed + 1).trim();
      }
    }

    return title;
  }

  /**
   * 상세 페이지의 상품 정보 표에서 항목 값을 읽습니다. (링크 / 판매처 / 가격 / 배송)
   */
  private String infoValueOf(Document document, String header) {

    for (Element row : document.select("table.market-info-view-table tr")) {
      Element th = row.selectFirst("th");
      Element td = row.selectFirst("td");

      if (th == null || td == null) {
        continue;
      }

      if (th.text().trim().startsWith(header)) {
        return td.text().trim();
      }
    }

    return null;
  }

  /**
   * 원화 표기(￦ 또는 KRW)인 가격만 숫자로 변환합니다. 외화나 범위 표기는 판별하지 않고 null 로 둡니다.
   */
  private Integer priceOf(String priceText) {

    if (priceText == null || priceText.isBlank()) {
      return null;
    }

    if (!priceText.contains("￦") && !priceText.contains("₩") && !priceText.contains("KRW")) {
      return null;
    }

    String digits = priceText.replaceAll("[^0-9]", "");

    if (digits.isEmpty()) {
      return null;
    }

    try {
      long price = Long.parseLong(digits);
      return price > Integer.MAX_VALUE ? null : (int) price;
    } catch (NumberFormatException e) {
      return null;
    }
  }

  /**
   * 구매 링크는 goToLink('base64') 로 감싸져 있어 디코딩해야 원본 URL 이 나옵니다.
   */
  private String purchaseLinkOf(Document document) {

    Element linkElement = document
        .selectFirst("table.market-info-view-table a[href*=goToLink]");

    if (linkElement == null) {
      return null;
    }

    Matcher matcher = PURCHASE_LINK_PATTERN.matcher(linkElement.attr("href"));

    if (!matcher.find()) {
      // 링크가 평문으로 노출된 경우를 위한 보완 처리
      return linkElement.text().trim().isEmpty() ? null : linkElement.text().trim();
    }

    try {
      return new String(Base64.getDecoder().decode(matcher.group(1)), StandardCharsets.UTF_8);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  /**
   * 본문은 서버 렌더링된 div 를 우선 사용하고, 비어 있으면 원본 textarea 값을 사용합니다.
   */
  private String contentHtmlOf(Document document) {

    Element rendered = document.selectFirst("#new_contents");

    if (rendered != null && !rendered.html().isBlank()) {
      return rendered.html();
    }

    Element origin = document.selectFirst("#org_contents");

    return origin == null ? "" : origin.val();
  }

  /**
   * 본문 HTML 을 평문으로 바꿉니다. 태그가 그대로 보이지 않도록 p / br 는 줄바꿈으로 옮깁니다.
   */
  private String contentTextOf(String contentHtml) {

    if (contentHtml == null || contentHtml.isBlank()) {
      return "";
    }

    Document content = Jsoup.parseBodyFragment(contentHtml);
    content.outputSettings(new Document.OutputSettings().prettyPrint(false));

    content.select("br").append("\\n");
    content.select("p, div, li, tr, h1, h2, h3, h4, h5, h6").append("\\n");

    String text = Jsoup.clean(content.body().html(), org.jsoup.safety.Safelist.none())
        .replace("\\n", "\n")
        .replace("&nbsp;", " ");

    text = org.jsoup.parser.Parser.unescapeEntities(text, false);

    // 빈 줄이 3 줄 이상 이어지면 2 줄로 줄입니다.
    return text.replaceAll("[ \\t]+\\n", "\n")
        .replaceAll("\\n{3,}", "\n\n")
        .trim();
  }

  private List<String> imageUrlsOf(String content) {

    if (content == null || content.isBlank()) {
      return List.of();
    }

    Set<String> imageUrls = new LinkedHashSet<>();

    for (Element image : Jsoup.parse(content).select("img[src]")) {
      String src = image.attr("src").trim();

      if (src.startsWith("http") && imageUrls.size() < MAX_IMAGE_COUNT) {
        imageUrls.add(src);
      }
    }

    return List.copyOf(imageUrls);
  }

}
