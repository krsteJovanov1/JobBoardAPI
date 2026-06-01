package com.example.jobboard.repository;

import com.example.jobboard.entity.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    Optional<Candidate> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByEmailAndDeletedAtIsNull(String email);
    Optional<Candidate> findByEmailAndDeletedAtIsNull(String email);
    Page<Candidate> findAllByDeletedAtIsNull(Pageable pageable);

    @Query("SELECT c FROM Candidate c WHERE c.deletedAt IS NULL AND " +
           "(LOWER(c.fullName) LIKE LOWER(CONCAT('%',:q,'%')) OR " +
           " LOWER(c.email)    LIKE LOWER(CONCAT('%',:q,'%')))")
    Page<Candidate> searchActive(@Param("q") String query, Pageable pageable);

    long countByDeletedAtIsNull();
}
