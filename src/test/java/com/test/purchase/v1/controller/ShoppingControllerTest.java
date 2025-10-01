package com.test.purchase.v1.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.test.purchase.common.exceptions.Exceptions;
import com.test.purchase.config.GlobalExceptionHandler;
import com.test.purchase.v1.model.request.PurchaseRequest;
import com.test.purchase.v1.model.response.ProductResponse;
import com.test.purchase.v1.model.response.PurchaseResponse;
import com.test.purchase.v1.service.ShopService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ShoppingController.class)
@Import(GlobalExceptionHandler.class)
class ShoppingControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ShopService shopService;

    @Test
    @DisplayName("상품 목록 조회 성공")
    void getProducts_Success() throws Exception {
        List<ProductResponse> productResponses = List.of(
                ProductResponse.builder().productId(1L).name("상품1").price(10000L).quantity(10L).build(),
                ProductResponse.builder().productId(2L).name("상품2").price(20000L).quantity(20L).build()
        );
        given(shopService.getProductList()).willReturn(productResponses);

        mockMvc.perform(get("/v1/shopping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].productId").value(1L))
                .andExpect(jsonPath("$.data[0].name").value("상품1"))
                .andExpect(jsonPath("$.data[1].productId").value(2L))
                .andExpect(jsonPath("$.data[1].name").value("상품2"))
                .andDo(print());
    }

    @Test
    @DisplayName("상품 주문 성공")
    void purchase_Success() throws Exception {
        PurchaseRequest.PurchaseProduct purchaseProduct = PurchaseRequest.PurchaseProduct.builder()
                .productId(1L)
                .quantity(1L)
                .build();
        PurchaseRequest request = PurchaseRequest.builder()
                .purchaseProduct(List.of(purchaseProduct))
                .build();

        PurchaseResponse response = PurchaseResponse.builder()
                .ordersId(101L)
                .orderDate(LocalDateTime.now())
                .totalPrice(10000L)
                .build();
        given(shopService.processPurchase(any(PurchaseRequest.class))).willReturn(response);

        mockMvc.perform(post("/v1/shopping")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.ordersId").value(101L))
                .andExpect(jsonPath("$.data.totalPrice").value(10000L))
                .andDo(print());
    }

    @Test
    @DisplayName("빈 구매 요청 시 400 Bad Request 응답")
    void purchase_withEmptyRequest_shouldReturnBadRequest() throws Exception {
        PurchaseRequest request = PurchaseRequest.builder()
                .purchaseProduct(Collections.emptyList())
                .build();

        mockMvc.perform(post("/v1/shopping")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("재고보다 많은 수량 주문 시 422 Unprocessable Entity 응답")
    void purchase_whenStockIsNotEnough_shouldReturnUnprocessableEntity() throws Exception {
        // given
        PurchaseRequest.PurchaseProduct purchaseProduct = PurchaseRequest.PurchaseProduct.builder()
                .productId(1L)
                .quantity(100L)
                .build();
        PurchaseRequest request = PurchaseRequest.builder()
                .purchaseProduct(List.of(purchaseProduct))
                .build();

        given(shopService.processPurchase(any(PurchaseRequest.class)))
                .willThrow(new Exceptions.NotEnoughQuantityException("재고가 부족합니다."));

        // when & then
        mockMvc.perform(post("/v1/shopping")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("재고가 부족합니다."));
    }

    @Test
    @DisplayName("여러 상품 중 하나만 재고 부족 시 422 Unprocessable Entity 응답")
    void purchase_whenOneOfProductsIsOutOfStock_shouldReturnUnprocessableEntity() throws Exception {
        // given
        PurchaseRequest.PurchaseProduct purchaseA = PurchaseRequest.PurchaseProduct.builder().productId(1L).quantity(1L).build();
        PurchaseRequest.PurchaseProduct purchaseB = PurchaseRequest.PurchaseProduct.builder().productId(2L).quantity(100L).build();
        PurchaseRequest request = PurchaseRequest.builder()
                .purchaseProduct(List.of(purchaseA, purchaseB))
                .build();

        given(shopService.processPurchase(any(PurchaseRequest.class)))
                .willThrow(new Exceptions.NotEnoughQuantityException("재고가 부족합니다."));

        // when & then
        mockMvc.perform(post("/v1/shopping")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("재고가 부족합니다."));
    }

    @Test
    @DisplayName("존재하지 않는 상품 ID로 주문 시 400 Bad Request 응답")
    void purchase_withInvalidProductId_shouldReturnBadRequest() throws Exception {
        // given
        PurchaseRequest.PurchaseProduct purchaseProduct = PurchaseRequest.PurchaseProduct.builder()
                .productId(99999L)
                .quantity(1L)
                .build();
        PurchaseRequest request = PurchaseRequest.builder()
                .purchaseProduct(List.of(purchaseProduct))
                .build();

        given(shopService.processPurchase(any(PurchaseRequest.class)))
                .willThrow(new Exceptions.NotFoundProductException("상품을 찾을 수 없습니다."));

        mockMvc.perform(post("/v1/shopping")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("상품을 찾을 수 없습니다."));
    }
}