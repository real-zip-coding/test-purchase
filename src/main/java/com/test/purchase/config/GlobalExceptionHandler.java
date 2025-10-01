package com.test.purchase.config;

import com.test.purchase.common.exceptions.Exceptions;
import com.test.purchase.common.model.CommonResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * 애플리케이션 전역에서 발생하는 예외를 처리하는 클래스입니다.
 */
@Slf4j
@RequiredArgsConstructor
@ControllerAdvice
public class GlobalExceptionHandler extends CommonResponse {
    /**
     * 예외를 처리하고 특정 HTTP 상태 코드로 응답 엔티티를 생성
     *
     * @param status 처리할 HTTP 상태 코드
     * @param e 처리할 예외
     * @return 주어진 상태 코드와 예외 메시지를 포함하는 응답 엔티티
     */
    private ResponseEntity<?> handleException(HttpStatus status, Exception e) {
        return this.resFail(status, e.getMessage());
    }

    /**
     * 일반적인 예외를 처리하고 활성화된 프로필에 따라 예외를 로깅
     *
     * @param e 처리할 일반 Exception
     * @return HTTP 상태 500 Internal Server Error를 포함하는 응답 엔티티
     */
    @ExceptionHandler(Exception.class)
    protected ResponseEntity<?> handleGeneralException(Exception e) {
        log.error("Exception TraceLog >>", e);
        return this.handleException(HttpStatus.INTERNAL_SERVER_ERROR, e);
    }

    /**
     * 구매요청에 대한 수량 부족 예외를 처리
     *
     * @param e 구매수량 부족 Exception
     * @return HTTP 상태 422 Unprocessable Entity 포함하는 응답 엔티티
     */
    @ExceptionHandler(Exceptions.NotEnoughQuantityException.class)
    protected ResponseEntity<?> handleNotEnoughQuantity(Exceptions.NotEnoughQuantityException e) {
        return this.handleException(HttpStatus.UNPROCESSABLE_ENTITY, e);
    }

    /**
     * 구매대상 확인 불가
     *
     * @param e NotFoundProductException
     * @return HTTP 상태 400 Bad Request 포함하는 응답 엔티티
     */
    @ExceptionHandler(Exceptions.NotFoundProductException.class)
    protected ResponseEntity<?> handleNotFoundProduct(Exceptions.NotFoundProductException e) {
        return this.handleException(HttpStatus.BAD_REQUEST, e);
    }

    /**
     * 유효성 검사 예외를 처리하고 필드 오류를 반환
     *
     * @param e 처리할 MethodArgumentNotValidException
     * @return 유효성 검사 오류 상세를 포함한 HTTP 상태 400 Bad Request 응답 엔티티
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        Map<String, Object> errors = new HashMap<>();
        for (ObjectError error : e.getBindingResult().getAllErrors()) {
            String fieldName = ((FieldError) error).getField();
            errors.put(fieldName, error.getDefaultMessage());
        }
        return this.resFail(HttpStatus.BAD_REQUEST, errors);
    }
}
