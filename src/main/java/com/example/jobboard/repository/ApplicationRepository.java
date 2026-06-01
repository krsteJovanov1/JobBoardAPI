package com.example.jobboard.repository;

import com.example.jobboard.dto.ApplicationsByPostingReportDTO;
import com.example.jobboard.entity.Application;
import com.example.jobboard.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Optional<Application> findByIdAndDeletedAtIsNull(Long id);

    // Used for the business invariant check:
    // a candidate already has an ACTIVE (PENDING or SHORTLIST) application for this posting
    @Query("SELECT COUNT(a) > 0 FROM Application a " +
           "WHERE a.posting.id = :postingId " +
           "AND a.candidate.id = :candidateId " +
           "AND a.deletedAt IS NULL " +
           "AND (a.status = com.example.jobboard.enums.ApplicationStatus.PENDING " +
           "  OR a.status = com.example.jobboard.enums.ApplicationStatus.SHORTLIST)")
    boolean existsActiveApplication(
        @Param("postingId")   Long postingId,
        @Param("candidateId") Long candidateId
    );

    // All applications for a candidate (paginated)
    Page<Application> findByCandidateIdAndDeletedAtIsNull(Long candidateId, Pageable pageable);

    // All applications for a posting (paginated)
    Page<Application> findByPostingIdAndDeletedAtIsNull(Long postingId, Pageable pageable);

    // Reporting: group by posting + status
    @Query("SELECT new com.example.jobboard.dto.ApplicationsByPostingReportDTO(" +
           "a.posting.id, a.posting.title, a.posting.companyName, a.status, COUNT(a)) " +
           "FROM Application a WHERE a.deletedAt IS NULL " +
           "GROUP BY a.posting.id, a.posting.title, a.posting.companyName, a.status " +
           "ORDER BY a.posting.id, a.status")
    List<ApplicationsByPostingReportDTO> getApplicationsByPostingReport();

    // Filter by posting and status
    Page<Application> findByPostingIdAndStatusAndDeletedAtIsNull(
        Long postingId, ApplicationStatus status, Pageable pageable);

    long countByDeletedAtIsNull();
}
