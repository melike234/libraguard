package com.libraguard.repository;

import com.libraguard.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByFullNameIgnoreCase(String fullName);

    boolean existsByFullNameIgnoreCaseAndIdNot(String fullName, Long id);

    @Query("""
            SELECT m FROM Member m
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(m.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(m.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:active IS NULL OR m.active = :active)
            ORDER BY m.id DESC
            """)
    List<Member> findMatchingMembers(@Param("keyword") String keyword, @Param("active") Boolean active);
}
