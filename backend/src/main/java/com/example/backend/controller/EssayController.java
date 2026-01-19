package com.example.backend.controller;

import com.example.backend.model.ApiResponse;
import com.example.backend.model.CorrectionResult;
import com.example.backend.model.Essay;
import com.example.backend.service.EssayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/essays")
public class EssayController {


    private final EssayService essayService;

    @Autowired
    public EssayController(EssayService essayService) {
        this.essayService = essayService;
    }

    /**
     * 提交作文进行批改
     */
    @PostMapping("/correct")
    public ApiResponse<CorrectionResult> correctEssay(@RequestBody Essay essay) {
        try {
            CorrectionResult result = essayService.correctEssay(essay);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error("批改失败: " + e.getMessage());
        }
    }

    /**
     * 保存作文
     */
    @PostMapping("/save")
    public ApiResponse<Long> saveEssay(@RequestBody Essay essay) {
        try {
            Long essayId = essayService.saveEssay(essay);
            return ApiResponse.success(essayId);
        } catch (Exception e) {
            return ApiResponse.error("保存失败: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<Essay>> getEssayHistory() {
        try {
            List<Essay> essays = essayService.getAllEssays();
            return ResponseEntity.ok(essays);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
