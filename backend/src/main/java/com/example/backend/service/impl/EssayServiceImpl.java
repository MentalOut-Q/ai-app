package com.example.backend.service.impl;

import com.example.backend.model.CorrectionResult;
import com.example.backend.model.Essay;
import com.example.backend.repository.EssayRepository;
import com.example.backend.service.AIServiceClient;
import com.example.backend.service.EssayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EssayServiceImpl implements EssayService {

    private final AIServiceClient aiServiceClient;
    private final EssayRepository essayRepository;
    private CorrectionResult correctionResult;

    @Autowired
    public EssayServiceImpl(AIServiceClient aiServiceClient, EssayRepository essayRepository) {
        this.aiServiceClient = aiServiceClient;
        this.essayRepository = essayRepository;
    }

    @Override
    public CorrectionResult correctEssay(Essay essay) {
        // 调用AI服务进行作文批改
        correctionResult = aiServiceClient.correctEssay(essay.getContent());
        return correctionResult;
    }

    @Override
    public Long saveEssay(Essay essay) {
        // 将修改后的内容设置到Essay实体
        essay.setCorrectedContent(correctionResult.getCorrectedContent());
        // 保存作文到数据库
        Essay savedEssay = essayRepository.save(essay);
        return savedEssay.getId();
    }

    @Override
    public List<Essay> getAllEssays() {
        return essayRepository.findAllByOrderByIdDesc();
    }

}
