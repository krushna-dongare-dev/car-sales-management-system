package com.carsales.carsales.service;

import com.carsales.carsales.dto.MonthlyCountDto;
import com.carsales.carsales.dto.UploadSalesResponse;
import com.carsales.carsales.dto.YearlyCountDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CarSalesService {
    UploadSalesResponse uploadCsv(MultipartFile file);
    List<YearlyCountDto> getYearlyCarsCount();
    List<MonthlyCountDto> getMonthlyCountByYear(int year);
}
