package com.carsales.carsales.service;

import com.carsales.carsales.dto.MonthlyCountDto;
import com.carsales.carsales.dto.UploadSalesResponse;
import com.carsales.carsales.dto.YearlyCountDto;
import com.carsales.carsales.entity.CarSales;
import com.carsales.carsales.repository.CarSalesRepository;
import lombok.AllArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CarSalesServiceImpl implements CarSalesService {
    private final CarSalesRepository repository;

    public CarSalesServiceImpl(CarSalesRepository repository) {
        this.repository = repository;
    }

    @Override
    public UploadSalesResponse uploadCsv(MultipartFile file) {

        List<CarSales> cars = new ArrayList<>();

        int failCount = 0;
        int totalRecords=0;
        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            //CsV Format
            CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                    .setHeader()  // Header
                    .setSkipHeaderRecord(true) // skip (Not treated as date)
                    .setIgnoreHeaderCase(true) // case-insensitive
                    .setTrim(true)
                    .build();
            CSVParser csvParser = CSVParser.parse(reader, csvFormat);
            for (CSVRecord record : csvParser) {
                totalRecords++;

                try {
                    String carNumber = record.get("Car Number");
                    boolean exists = repository.existsByCarNumber(carNumber);

                    if (exists) {
                        failCount++;
                        System.out.println("Duplicate data found " + carNumber);
                        continue;
                    }
                    CarSales carSales = new CarSales();
                    carSales.setCarNumber(record.get("Car Number"));
                    carSales.setBrand(record.get("Brand"));
                    carSales.setModel(record.get("Model"));
                    carSales.setColor(record.get("Color"));
                    carSales.setYear(Integer.parseInt(record.get("Year")));
                    carSales.setDateOfPurchase(LocalDate.parse(record.get("Date of Purchase"), DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                    carSales.setTimeOfPurchase(LocalTime.parse(record.get("Time of Purchase")));
                    carSales.setPrice(Long.parseLong(record.get("Price (Rs)")));
                    carSales.setMileage(Double.parseDouble(record.get("Mileage (Km/l)")));
                    carSales.setEngine(Integer.parseInt(record.get("Engine (cc)")));
                    carSales.setFuelType(record.get("Fuel Type"));
                    carSales.setPaymentMode(record.get("Payment Mode"));
                    carSales.setState(record.get("State"));
                    carSales.setCity(record.get("City"));
                    carSales.setCustomerName(record.get("Customer Name"));
                    carSales.setContactNumber(record.get("Contact Number"));
                    carSales.setEmail(record.get("Email"));
                    carSales.setWarrantyPeriod(Integer.parseInt(record.get("Warranty Period (years)")));

                    cars.add(carSales);
                }catch (Exception e){
                    failCount++;
                    System.out.println("Failed to process row "+record.getRecordNumber());
                    e.printStackTrace();
                }
            }
            if (!cars.isEmpty()) {
                System.out.println("Total records: " + totalRecords);
                System.out.println("Failed records: " + failCount);
                System.out.println("Records ready to save: " + cars.size());

                if (!cars.isEmpty()) {
                    System.out.println("Calling saveAll...");
                    repository.saveAll(cars);
                    System.out.println("saveAll completed...");
                } else {
                    System.out.println("Cars list is empty. Nothing to save.");
                }
                repository.saveAll(cars);
            }
        } catch (Exception exception) {
            throw new RuntimeException("Unable to parse CSV: " + exception.getMessage());
        }
        int successCount=totalRecords-failCount;
        return new UploadSalesResponse(totalRecords,successCount,failCount);
    }

    @Override
    public List<YearlyCountDto> getYearlyCarsCount() {
        return repository.getYearlyCount();
    }

    @Override
    public List<MonthlyCountDto> getMonthlyCountByYear(int year) {
        List<MonthlyCountDto> data = repository.getMonthlyyCountByYear(year);

        Map<Integer, Long> map = data.stream()
                .collect(Collectors.toMap(
                        MonthlyCountDto::month,
                        MonthlyCountDto::count
                ));
        ArrayList<MonthlyCountDto> result = new ArrayList<>();
        for(int i =1; i<=12; i++){
            result.add(new MonthlyCountDto(
                i,
                map.getOrDefault(i, 0L)
            ));
        }
        return result;
    }
}
