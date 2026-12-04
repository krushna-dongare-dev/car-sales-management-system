package com.carsales.carsales.controller;

import com.carsales.carsales.commons.response.ApiResponse;
import com.carsales.carsales.dto.MonthlyCountDto;
import com.carsales.carsales.dto.UploadSalesResponse;
import com.carsales.carsales.dto.YearlyCountDto;
import com.carsales.carsales.service.CarSalesService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/car-sales")
public class CarSalesController {
    private final CarSalesService salesService;

    public CarSalesController(CarSalesService salesService) {
        this.salesService = salesService;
    }

    @PostMapping("/upload-csv")
    public ResponseEntity<ApiResponse<UploadSalesResponse>> uploadFile(
            @RequestParam(value = "file", required = false) MultipartFile file) {

        if ( file == null || file.isEmpty()) {

            UploadSalesResponse response = new UploadSalesResponse(0, 0, 0);

            ApiResponse<UploadSalesResponse> apiResponse = new ApiResponse<UploadSalesResponse>(
                    false,
                    "file is Empty",
                    response,
                    HttpStatus.BAD_REQUEST.value()
            );

            return new ResponseEntity<ApiResponse<UploadSalesResponse>>(apiResponse, HttpStatus.BAD_REQUEST);
        }
           // res
        UploadSalesResponse response =salesService.uploadCsv(file);
        ApiResponse<UploadSalesResponse> apiResponse = getApiResponse(response);
        return ResponseEntity.ok(apiResponse);
    }
        private static ApiResponse<UploadSalesResponse> getApiResponse(UploadSalesResponse response){
           String message;
           boolean success;

           if(response.getFailedCount()==0){
               message="All records uploaded successfully";
               success=true;
           }
           else if(response.getSuccessCount()==0){
               message="All records fail to upload";
               success=false;
            }else{
               message="Uploaded with some errors "+response.getFailedCount()+" rows failed";
               success=false;           }
            return new ApiResponse<UploadSalesResponse>(success,message,response,HttpStatus.OK.value());
        }
        @GetMapping("/yearly-count")
        public ResponseEntity<ApiResponse<List<YearlyCountDto>>> yearlyCount(){
            List<YearlyCountDto> carsCount = salesService.getYearlyCarsCount();
            ApiResponse<List<YearlyCountDto>> response = new ApiResponse<List<YearlyCountDto>>(
                    true,
                    "Data Read Successfully",
                    carsCount,
                    HttpStatus.OK.value()
                    );
            return ResponseEntity.ok(response);

        }
        @GetMapping("/monthly-count")
        public ResponseEntity<ApiResponse<List<MonthlyCountDto>>> monthlyCount(
                @RequestParam int year){
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Monthly Data read successfully",
                        salesService.getMonthlyCountByYear(year),
                        HttpStatus.OK.value()
                )
        );

        }
}