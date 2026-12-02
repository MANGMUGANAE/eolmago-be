package com.mangmuganae.eolmago.domain.reportpost.repository;

import com.mangmuganae.eolmago.domain.dealpost.entity.DealPost;
import com.mangmuganae.eolmago.domain.reportpost.entity.ReportPost;
import com.mangmuganae.eolmago.domain.user.entity.User;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportPostRepository extends JpaRepository<ReportPost, Long> {

  @Query("select count(*) from ReportPost r where r.dealPost = :dealPost")
  long findReportPostCountByDealPost(DealPost dealPost);

  boolean existsByDealPostAndUser(DealPost dealPost, User user);

  /**
   * 어드민 목록에 표시할 누적 신고 건수를 글 단위로 한 번에 조회합니다.
   * 글마다 따로 세지 않도록 페이지의 글 전체를 한 번에 가져옵니다.
   */
  @Query("select reportPost.dealPost.id as dealPostId, count(reportPost) as reportCount "
      + "from ReportPost reportPost "
      + "where reportPost.dealPost.id in :dealPostIds "
      + "group by reportPost.dealPost.id")
  List<DealPostReportCount> countByDealPostIds(@Param("dealPostIds") Collection<Long> dealPostIds);

  void deleteAllByDealPost(DealPost dealPost);

  /**
   * 글 ID 와 해당 글의 신고 건수를 담는 조회 전용 타입입니다.
   */
  interface DealPostReportCount {

    Long getDealPostId();

    long getReportCount();
  }

}
