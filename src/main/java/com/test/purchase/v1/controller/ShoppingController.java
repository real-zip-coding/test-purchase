package com.test.purchase.v1.controller;

import jakarta.validation.Valid;
import com.test.purchase.common.model.CommonResponse;
import com.test.purchase.v1.model.response.ProductResponse;
import com.test.purchase.v1.model.request.PurchaseRequest;
import com.test.purchase.v1.model.response.PurchaseResponse;
import com.test.purchase.v1.service.ShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RequestMapping("/v1/shopping")
@RestController
public class ShoppingController extends CommonResponse {
    // Service
    private final ShopService shopService;

    @GetMapping
    public ResponseEntity<ResponsePattern<List<ProductResponse>>> getProductList() {
        return this.resSuccess(shopService.getProductList());
    }

    @PostMapping
    public ResponseEntity<ResponsePattern<PurchaseResponse>> processPurchase(
            @RequestBody @Valid PurchaseRequest purchaseRequest) {
        return this.resSuccess(shopService.processPurchase(purchaseRequest));
    }
}
