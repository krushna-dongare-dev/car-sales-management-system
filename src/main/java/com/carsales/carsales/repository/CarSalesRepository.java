package com.carsales.carsales.repository;

import com.carsales.carsales.dto.MonthlyCountDto;
import com.carsales.carsales.dto.YearlyCountDto;

import com.carsales.carsales.entity.CarSales;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarSalesRepository extends JpaRepository<CarSales,Long> {
    boolean existsByCarNumber(String carNumber);

    @Query(""" 
              select new com.carsales.carsales.dto.YearlyCountDto(c.year,count(c))
              from CarSales c
              Group by c.year
              Order by c.year
    """)
    List<YearlyCountDto> getYearlyCount();


    @Query(""" 
              select new com.carsales.carsales.dto.MonthlyCountDto(
                  MONTH(c.dateOfPurchase), COUNT(c)
                  )
              from CarSales c
             WHERE YEAR(c.dateOfPurchase)= :year
             GROUP BY MONTH(c.dateOfPurchase)
             ORDER BY MONTH(c.dateOfPurchase)
    """)
    List<MonthlyCountDto> getMonthlyyCountByYear(@Param("year") int year);

}
