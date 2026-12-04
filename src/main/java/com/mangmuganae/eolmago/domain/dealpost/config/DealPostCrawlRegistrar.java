package com.mangmuganae.eolmago.domain.dealpost.config;

import com.mangmuganae.eolmago.domain.category.entity.Category;
import com.mangmuganae.eolmago.domain.category.repository.CategoryRepository;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.domain.dealpost.entity.DealPostStatus;
import com.mangmuganae.eolmago.domain.dealpost.repository.DealPostRepository;
import com.mangmuganae.eolmago.domain.imagefile.entity.ImageFile;
import com.mangmuganae.eolmago.domain.imagefile.repository.ImageFileRepository;
import com.mangmuganae.eolmago.domain.notification.config.NotificationWaitingManage;
import com.mangmuganae.eolmago.domain.notification.dto.NotificationWaitingObject;
import com.mangmuganae.eolmago.domain.store.entity.Store;
import com.mangmuganae.eolmago.domain.store.repository.StoreRepository;
import com.mangmuganae.eolmago.domain.user.entity.User;
import com.mangmuganae.eolmago.domain.user.repository.UserRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 수집한 글을 핫딜 글로 저장합니다. 수집 루프와 다른 빈으로 둬야 @Transactional 프록시가 적용됩니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DealPostCrawlRegistrar {

  /** 업로드자로 사용할 계정 ID */
  private static final long UPLOADER_USER_ID = 2L;

  /** 매칭되는 카테고리가 없을 때 사용할 카테고리명 */
  private static final String DEFAULT_CATEGORY_NAME = "기타";

  /** 퀘이사존 카테고리 라벨을 우리 카테고리명으로 옮깁니다. */
  private static final Map<String, String> CATEGORY_NAMES = Map.of(
      "PC/하드웨어", "가전·디지털",
      "노트북/모바일", "가전·디지털",
      "가전/TV", "가전·디지털",
      "게임/SW", "기타",
      "상품권/쿠폰", "상품권·쿠폰",
      "생활/식품", "생활용품",
      "패션/의류", "패션·잡화",
      "포인트/래플", "기타",
      "기타", "기타"
  );

  /** 퀘이사존 판매처 라벨과 store 테이블 판매처명이 다른 경우의 대응표 */
  private static final Map<String, String> STORE_NAME_ALIASES = Map.of(
      "지마켓", "G마켓",
      "알리", "알리익스프레스",
      "SSG", "SSG닷컴",
      "네이버", "네이버쇼핑",
      "카카오 톡딜", "카카오쇼핑",
      "토스쇼핑", "토스",
      "레노버코리아", "레노버"
  );

  private final DealPostRepository dealPostRepository;
  private final ImageFileRepository imageFileRepository;
  private final UserRepository userRepository;
  private final CategoryRepository categoryRepository;
  private final StoreRepository storeRepository;
  private final NotificationWaitingManage notificationWaitingManage;

  /**
   * 핫딜 글과 본문 이미지를 한 트랜잭션으로 저장합니다. 3단계 검증은 통과 상태(1)로 저장합니다.
   */
  @Transactional
  public boolean register(QuasarzoneDealPostDto crawled) {

    User uploader = userRepository.findById(UPLOADER_USER_ID).orElse(null);

    if (uploader == null) {
      log.warn("업로드자 계정(id={})이 없어 퀘이사존 핫딜 등록을 건너뜁니다.", UPLOADER_USER_ID);
      return false;
    }

    Category category = categoryOf(crawled.categoryName());
    String keyword = crawled.productName();

    DealPost dealPost = DealPost.createHold(
        crawled.purchaseLink(),
        crawled.productName(),
        crawled.productPrice(),
        crawled.content(),
        uploader,
        category,
        storeOf(crawled.storeName())
    );

    // 운영자가 수집한 글이므로 3단계 검증을 통과 처리합니다. (저장 전에 적용해야 1 로 들어갑니다)
    dealPost.passLinkVerification();
    dealPost.passReliabilityVerification();
    dealPost.passAdvertisementVerification();

    if (crawled.ended()) {
      dealPost.updateDealPostStatus(DealPostStatus.ENDED);
    }

    DealPost saved = dealPostRepository.save(dealPost);

    saveImageFiles(crawled.imageUrls(), saved);

    // 알림 처리
    NotificationWaitingObject notificationWaitingObject = NotificationWaitingObject.builder()
        .category(category)
        .keyword(keyword)
        .dealPost(saved)
        .user(uploader)
        .build();

    notificationWaitingManage.add(notificationWaitingObject);

    return true;
  }

  private void saveImageFiles(List<String> imageUrls, DealPost dealPost) {

    for (String imageUrl : imageUrls) {
      imageFileRepository.save(ImageFile.of(imageUrl, dealPost));
    }
  }

  /**
   * 퀘이사존 카테고리 라벨에 대응하는 카테고리를 찾습니다. 대응표에 없으면 기타로 넣습니다.
   */
  private Category categoryOf(String categoryName) {

    String targetName = CATEGORY_NAMES
        .getOrDefault(categoryName == null ? "" : categoryName.trim(), DEFAULT_CATEGORY_NAME);

    String normalized = normalize(targetName);

    Category fallback = null;

    for (Category category : categoryRepository.findAll()) {
      String candidate = normalize(category.getCategoryName());

      if (candidate.equals(normalized)) {
        return category;
      }

      if (candidate.equals(normalize(DEFAULT_CATEGORY_NAME))) {
        fallback = category;
      }
    }

    return fallback;
  }

  /**
   * 퀘이사존 판매처 라벨에 해당하는 판매처를 찾습니다. 찾지 못하면 null 로 둡니다.
   */
  private Store storeOf(String storeName) {

    if (storeName == null || storeName.isBlank()) {
      return null;
    }

    String trimmed = storeName.trim();

    Store store = storeRepository.findByStoreName(trimmed).orElse(null);

    if (store != null) {
      return store;
    }

    String alias = STORE_NAME_ALIASES.get(trimmed);

    if (alias != null) {
      store = storeRepository.findByStoreName(alias).orElse(null);

      if (store != null) {
        return store;
      }
    }

    return storeRepository.findByStoreNameContaining(trimmed).stream().findFirst().orElse(null);
  }

  private String normalize(String value) {

    return value == null ? "" : value.replaceAll("[^0-9a-zA-Z가-힣]", "").toLowerCase();
  }

}
