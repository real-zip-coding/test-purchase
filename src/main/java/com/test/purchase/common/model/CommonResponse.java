package com.test.purchase.common.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import javax.lang.model.type.ErrorType;
import java.util.Map;

@Slf4j
public class CommonResponse {
    @SuppressWarnings("unchecked")
    public <T> ResponseEntity<ResponsePattern<T>> resSuccess(T contents) {
        return ResponseEntity.ok(
            (ResponsePattern<T>) ResponsePattern.builder()
                    .result(true)
                    .data(contents)
                    .build()
        );
    }

    public ResponseEntity<ResFailPattern> resFail(HttpStatus status, String errorMessage) {
        return ResponseEntity
                .status(status)
                .body(
                        ResFailPattern.builder()
                        .result(false)
                        .message(errorMessage)
                        .build()
                );
    }

    public ResponseEntity<ResFailPattern> resFail(HttpStatus status, Map<String, Object> errors) {
        return ResponseEntity
                .status(status)
                .body(
                    ResFailPattern.builder()
                        .result(false)
                        .errors(errors)
                        .build()
                );
    }

    @Getter
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ResponsePattern<T> {
        boolean result;
        T data;
    }

    @Builder
    @Getter
    public static class ResFailPattern {
        boolean result;

        @JsonInclude(JsonInclude.Include.NON_NULL)
        String message;

        @JsonInclude(JsonInclude.Include.NON_NULL)
        Object errors;
    }
}