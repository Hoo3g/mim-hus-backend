// infrastructure/persistence/repository/StudentJpaRepository.java (Updated)
package com.mimhus.user_module.infrastructure.persistence.repository;

import com.mimhus.user_module.infrastructure.persistence.entity.StudentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentJpaRepository extends JpaRepository<StudentEntity, UUID>, JpaSpecificationExecutor<StudentEntity> {

    Optional<StudentEntity> findByUserId(UUID userId);

    Optional<StudentEntity> findByEmail(String email);

    Optional<StudentEntity> findByPhone(String phone);

    boolean existsByUserId(UUID userId);

    void deleteByUserId(UUID userId);

    // Location
    List<StudentEntity> findByCity(String city);

    List<StudentEntity> findByDistrict(String district);

    List<StudentEntity> findByCityAndDistrict(String city, String district);

    // Price range
    @Query("SELECT t FROM StudentEntity t WHERE " +
            "(:minRate IS NULL OR t.hourlyRateMin >= :minRate) AND " +
            "(:maxRate IS NULL OR t.hourlyRateMax <= :maxRate)")
    List<StudentEntity> findByHourlyRateRange(
            @Param("minRate") BigDecimal minRate,
            @Param("maxRate") BigDecimal maxRate
    );

    // Status
    List<StudentEntity> findByIsFeaturedTrue();

    List<StudentEntity> findByIsAvailableTrue();

    List<StudentEntity> findByIsActiveTrue();

    List<StudentEntity> findByIsVerifiedTrue();

    // Rating and Experience
    List<StudentEntity> findByRatingGreaterThanEqual(BigDecimal minRating);

    List<StudentEntity> findByTeachingExperienceGreaterThanEqual(Integer minYears);

    // Statistics
    long countByCity(String city);

    // Advanced search
    @Query("""
        SELECT DISTINCT t FROM StudentEntity t
        LEFT JOIN StudentSubjectEntity ts ON t.id = ts.studentId
        LEFT JOIN StudentGradeEntity tg ON t.id = tg.studentId
        WHERE 1=1
        AND (:subjectId IS NULL OR ts.subjectId = :subjectId)
        AND (:gradeId IS NULL OR tg.gradeId = :gradeId)
        AND (:city IS NULL OR t.city = :city)
        AND t.isActive = true
        AND t.isAvailable = true
        """)
    List<StudentEntity> searchStudents(
            @Param("subjectId") UUID subjectId,
            @Param("gradeId") UUID gradeId,
            @Param("city") String city
    );

    @Query("""
    SELECT DISTINCT t FROM StudentEntity t
    LEFT JOIN StudentSubjectEntity ts ON t.id = ts.studentId
    LEFT JOIN StudentGradeEntity tg ON t.id = tg.studentId
    WHERE (:subjectIds IS NULL OR ts.subjectId IN :subjectIds)
      AND (:gradeIds IS NULL OR tg.gradeId IN :gradeIds)
      AND (:city IS NULL OR t.city = :city)
      AND (:district IS NULL OR t.district = :district)
      AND (:minRate IS NULL OR t.hourlyRateMin >= :minRate)
      AND (:maxRate IS NULL OR t.hourlyRateMax <= :maxRate)
      AND (:minRating IS NULL OR t.rating >= :minRating)
      AND (:minExperience IS NULL OR t.teachingExperience >= :minExperience)
      AND (:isFeatured IS NULL OR t.isFeatured = :isFeatured)
      AND (:isAvailable IS NULL OR t.isAvailable = :isAvailable)
      AND (:isVerified IS NULL OR t.isVerified = :isVerified)
      AND (:isActive IS NULL OR t.isActive = :isActive)
    """)
    List<StudentEntity> findByFilters(
            @Param("subjectIds") List<UUID> subjectIds,
            @Param("gradeIds") List<UUID> gradeIds,
            @Param("city") String city,
            @Param("district") String district,
            @Param("minRate") BigDecimal minRate,
            @Param("maxRate") BigDecimal maxRate,
            @Param("minRating") BigDecimal minRating,
            @Param("minExperience") Integer minExperience,
            @Param("isFeatured") Boolean isFeatured,
            @Param("isAvailable") Boolean isAvailable,
            @Param("isVerified") Boolean isVerified,
            @Param("isActive") Boolean isActive
    );
}
