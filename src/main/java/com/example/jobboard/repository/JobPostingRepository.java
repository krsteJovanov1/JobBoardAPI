package com.example.jobboard.repository;

import com.example.jobboard.entity.JobPosting;
import com.example.jobboard.enums.PostingStatus;
import com.example.jobboard.enums.Seniority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {

    Optional<JobPosting> findByIdAndDeletedAtIsNull(Long id);
    Page<JobPosting> findAllByDeletedAtIsNull(Pageable pageable);

    // Multi-field search: title, location, seniority, tag (all optional filters)
    @Query("SELECT p FROM JobPosting p WHERE p.deletedAt IS NULL " +
           "AND (:title IS NULL     OR LOWER(p.title)    LIKE LOWER(CONCAT('%',:title,'%'))) " +
           "AND (:location IS NULL  OR LOWER(p.location) LIKE LOWER(CONCAT('%',:location,'%'))) " +
           "AND (:seniority IS NULL OR p.seniority = :seniority) " +
           "AND (:tag IS NULL       OR LOWER(p.tags) LIKE LOWER(CONCAT('%',:tag,'%'))) " +
           "AND (:status IS NULL    OR p.status = :status)")
    Page<JobPosting> search(
        @Param("title")     String title,
        @Param("location")  String location,
        @Param("seniority") Seniority seniority,
        @Param("tag")       String tag,
        @Param("status")    PostingStatus status,
        Pageable pageable
    );

    long countByDeletedAtIsNull();
}
