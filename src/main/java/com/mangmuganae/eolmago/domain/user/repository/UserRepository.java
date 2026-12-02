package com.mangmuganae.eolmago.domain.user.repository;

import com.mangmuganae.eolmago.domain.user.entity.Role;
import com.mangmuganae.eolmago.domain.user.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByUuid(String uuid);

  Optional<User> findByProviderId(String providerId);

  /**
   * 어드민 회원 목록 조회입니다. 닉네임으로 검색할 수 있고, 탈퇴한 회원은 제외합니다.
   * 권한을 관리하는 화면이므로 어드민을 먼저 보여주고, 그 다음 일반 회원을 최근 가입순으로 보여줍니다.
   */
  @Query(value = """
      select user from User user
      left join fetch user.file
      where (user.deleteYn is null or user.deleteYn = 'N')
        and (:keyword is null or user.nickname like concat('%', :keyword, '%'))
      order by case when user.role = :adminRole then 0 else 1 end,
        user.createdAt desc, user.id desc
      """,
      countQuery = """
      select count(user) from User user
      where (user.deleteYn is null or user.deleteYn = 'N')
        and (:keyword is null or user.nickname like concat('%', :keyword, '%'))
      """)
  Page<User> searchForAdmin(@Param("keyword") String keyword, @Param("adminRole") Role adminRole,
      Pageable pageable);

}
