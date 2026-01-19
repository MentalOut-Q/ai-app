package com.example.backend.service;

import com.example.backend.model.CorrectionResult;
import com.example.backend.model.Essay;

import java.util.List;

public interface EssayService {
    CorrectionResult correctEssay(Essay essay);
    Long saveEssay(Essay essay);
    List<Essay> getAllEssays();
}
