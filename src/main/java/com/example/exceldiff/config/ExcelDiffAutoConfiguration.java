package com.example.exceldiff.config;

import com.example.exceldiff.comparator.DefaultFieldCompareStrategy;
import com.example.exceldiff.comparator.FieldCompareStrategy;
import com.example.exceldiff.comparator.IgnoreFieldsCompareStrategy;
import com.example.exceldiff.reader.ExcelReader;
import com.example.exceldiff.reader.PoiStreamingExcelReader;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ExcelDiffProperties.class)
public class ExcelDiffAutoConfiguration {

    @Bean
    public PoiStreamingExcelReader poiStreamingExcelReader(ExcelDiffProperties properties) {
        return new PoiStreamingExcelReader(properties.getBatchSize());
    }

    @Bean
    public ExcelReader excelReader(PoiStreamingExcelReader poiStreamingExcelReader) {
        return poiStreamingExcelReader;
    }

    @Bean
    public FieldCompareStrategy fieldCompareStrategy(ExcelDiffProperties properties) {
        return new IgnoreFieldsCompareStrategy(
                new DefaultFieldCompareStrategy(),
                properties.getDefaultIgnoreFields()
        );
    }
}
