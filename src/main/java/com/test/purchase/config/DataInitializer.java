package com.test.purchase.config;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) throws IOException, CsvValidationException {
        // 1. JdbcTemplate을 사용하여 데이터 존재 여부 확인
        Integer count = Optional.ofNullable(
                jdbcTemplate.queryForObject("SELECT count(*) FROM product", Integer.class)
        ).orElse(0);

        if (count > 0) {
            log.info("상품 데이터가 이미 존재하므로 초기화를 건너뜁니다.");
            return;
        }

        log.info("`products.csv` 파일로부터 상품 데이터 초기화를 시작합니다.");

        ClassPathResource resource = new ClassPathResource("products.csv");
        List<Object[]> batchArgs = new ArrayList<>();

        try (CSVReader reader = new CSVReaderBuilder(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))
                .withSkipLines(1) // 헤더 건너뛰기
                .build()) {

            String[] line;
            while ((line = reader.readNext()) != null) {
                if (line.length == 4) {
                    batchArgs.add(new Object[]{
                            Long.parseLong(line[0].trim()), // productId
                            line[1].trim(),                  // name
                            Integer.parseInt(line[2].trim()),// price
                            Integer.parseInt(line[3].trim()),// quantity
                            0L                               // version 초기값
                    });
                }
            }
        }

        jdbcTemplate.batchUpdate(
                "INSERT INTO product (product_id, name, price, quantity, version) VALUES (?, ?, ?, ?, ?)",
                batchArgs
        );

        log.info("{}개의 상품 데이터 초기화를 완료했습니다.", batchArgs.size());
    }
}