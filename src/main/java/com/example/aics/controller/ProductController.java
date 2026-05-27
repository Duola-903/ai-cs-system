package com.example.aics.controller;

import com.example.aics.common.Result;
import com.example.aics.entity.CsProduct;
import com.example.aics.service.ToolService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ToolService toolService;

    @GetMapping("/list")
    public Result<List<CsProduct>> listProducts() {
        return Result.ok(toolService.listAllProducts());
    }

    @GetMapping("/{id}")
    public Result<CsProduct> getProduct(@PathVariable Long id) {
        CsProduct product = toolService.getProductDetail(id);
        return product != null ? Result.ok(product) : Result.fail(404, "商品不存在");
    }
}
