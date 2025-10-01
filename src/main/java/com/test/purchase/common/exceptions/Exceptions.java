package com.test.purchase.common.exceptions;

/**
 * exception 정의 class
 */
public class Exceptions {
    /**
     * GlobalExceptionHandler 에서 exception trace 를 로깅 하고 싶지 않을 때 상속 하여 사용
     */
    public static class NoTrace extends RuntimeException {
        public NoTrace(String msg) {
            super(msg);
        }

        public NoTrace(String msg, Exception e) {
            super(msg, e);
        }
    }

    /**
     * 구매대상 미확인 Exception
     */
    public static class NotFoundProductException extends NoTrace {
        public NotFoundProductException(String msg) {
            super(msg);
        }
    }

    /**
     * 구매수량 부족 Exception
     */
    public static class NotEnoughQuantityException extends NoTrace {
        public NotEnoughQuantityException(String msg) {
            super(msg);
        }
    }

    /**
     * 구매 재시도 횟수 초과
     */
    public static class PurchaseFail extends NoTrace {
        public PurchaseFail(String msg) {
            super(msg);
        }
    }





    /**
     * Google 인증 실패 및 사용자정보획득 실패
     */
    public static class GoogleOauth2Exception extends RuntimeException {
        public GoogleOauth2Exception() {
            super(NotEnoughQuantityException.class.getSimpleName());
        }

        public GoogleOauth2Exception(String msg) {
            super(msg);
        }
    }
}