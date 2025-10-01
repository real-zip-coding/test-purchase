package com.test.purchase.config;

import com.test.purchase.common.model.CommonResponse;
import com.test.purchase.common.model.LogEntry;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class LogAspect {
    /**
     * @RestController로 주석이 달린 클래스의 모든 메소드에 대한 Pointcut
     */
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controller() {
    }

    /**
     * 컨트롤러 메소드가 실행되기 전에 HTTP 요청의 세부 사항을 로깅
     *
     * @param joinPoint 메소드 서명과 인수에 접근할 수 있는 객체
     */
    @Before("controller()")
    public void logBefore(JoinPoint joinPoint) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String requestUri = request.getRequestURI();
        String method = request.getMethod();
        String argument = Arrays.toString(joinPoint.getArgs());
        String clientIp = this.getClientIP(request);

        LogEntry logEntry = LogEntry.builder()
                .requestUri(requestUri)
                .method(method)
                .argument(argument)
                .clientIp(clientIp)
                .build();

        log.info(logEntry.toString());
    }

    /**
     * 컨트롤러 메소드가 정상적으로 실행된 후 응답의 세부 사항을 로깅
     *
     * @param joinPoint 메소드 서명과 인수에 접근할 수 있는 객체
     * @param result    메소드의 반환 값
     */
    @AfterReturning(pointcut = "controller()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String requestUri = request.getRequestURI();
        String clientIp = this.getClientIP(request);

        // 응답이 ResponseEntity 인스턴스인 경우
        if (!(result instanceof ResponseEntity<?> responseEntity))
            return;

        int statusCode = responseEntity.getStatusCodeValue();
        LogEntry.LogEntryBuilder logEntryBuilder = LogEntry.builder()
                .requestUri(requestUri)
                .clientIp(clientIp);

        // 응답 상태 코드에 따라 로깅할 데이터 설정
        if (statusCode < HttpStatus.BAD_REQUEST.value()) {
            Object body = responseEntity.getBody();
            if (body instanceof CommonResponse.ResponsePattern responsePattern)
                logEntryBuilder.responseData(responsePattern.getData());
        } else {
            logEntryBuilder.errorMsg("unknown error");
        }

        LogEntry logEntry = logEntryBuilder.build();
        log.info(logEntry.toString());
    }

    /**
     * 트랜잭션 메소드 호출에 대한 로깅을 처리
     *
     * @param pjp ProceedingJoinPoint를 통해 메소드 호출을 제어
     * @return 메소드 호출 결과
     * @throws Throwable 메소드 실행 중 발생한 예외
     */
    @Around("execution(@org.springframework.transaction.annotation.Transactional * *(..))")
    public Object transactionLogger(ProceedingJoinPoint pjp) throws Throwable {
        StringBuilder sb = getParameters(pjp);
        log.info("Transaction call - location : {}, param : {}", pjp, sb);
        return pjp.proceed();
    }

    /**
     * 특정 경로의 메소드에서 발생한 예외를 로깅
     *
     * @param jp JoinPoint를 통해 메소드 서명 및 인수에 접근
     * @param e  발생한 예외
     */
    @AfterThrowing(
            pointcut = "execution(* com.test.purchase.v1.repository.*.*(..)) "
                    + "|| execution(* com.test.purchase.v1.service.*.*(..)) ",
            throwing = "e"
    )
    public void afterThrowing(JoinPoint jp, Exception e) {
        StringBuilder sb = getParameters(jp);
        log.error("location : {}, param : {}", jp, sb, e);
    }

    /**
     * HTTP 요청 헤더에서 클라이언트 IP를 추출
     *
     * @param request HTTP 요청 객체
     * @return 클라이언트 IP 주소
     */
    private String getClientIP(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (isValidIP(ipAddress))
            return ipAddress;

        ipAddress = request.getHeader("Proxy-Client-IP");
        if (isValidIP(ipAddress))
            return ipAddress;

        ipAddress = request.getHeader("WL-Proxy-Client-IP");
        if (isValidIP(ipAddress))
            return ipAddress;

        return request.getRemoteAddr();
    }

    /**
     * IP 주소가 유효한지 확인
     *
     * @param ipAddress 검사할 IP 주소
     * @return IP 주소가 유효하면 true or false
     */
    private boolean isValidIP(String ipAddress) {
        return ipAddress != null && !ipAddress.isEmpty() && !"unknown".equalsIgnoreCase(ipAddress);
    }

    /**
     * JoinPoint의 메소드 인수를 문자열로 변환
     *
     * @param _jp JoinPoint 객체
     * @return 인수를 문자열로 변환한 StringBuilder 객체
     */
    private StringBuilder getParameters(JoinPoint _jp) {
        Object[] args = _jp.getArgs();
        StringBuilder sb = new StringBuilder();
        if (args != null) {
            for (Object arg : args) {
                if (arg != null) {
                    if (sb.length() > 0) {
                        sb.append(",");
                    }
                    sb.append(arg.toString());
                }
            }
        }
        return sb;
    }
}
