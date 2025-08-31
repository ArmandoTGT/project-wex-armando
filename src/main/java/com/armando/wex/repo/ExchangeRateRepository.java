package com.armando.wex.repo;

import com.armando.wex.domain.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    @Query("""
        SELECT e FROM ExchangeRate e
         WHERE LOWER(e.description) = LOWER(:description)
           AND e.effectiveDate <= :purchaseDate
           AND e.effectiveDate >= :sixMonthsBefore
         ORDER BY e.effectiveDate DESC
    """ )
    List<ExchangeRate> findEligibleByExact(@Param("description") String description,
                                           @Param("purchaseDate") LocalDate purchaseDate,
                                           @Param("sixMonthsBefore") LocalDate sixMonthsBefore);


    @Query("""
        SELECT e FROM ExchangeRate e
         WHERE LOWER(e.description) LIKE LOWER(CONCAT('%', :description, '%'))
         ORDER BY e.description ASC, e.effectiveDate DESC
    """ )
    List<ExchangeRate> search(@Param("description") String description);
}
