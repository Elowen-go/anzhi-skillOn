package com.skillon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skillon.entity.Evaluation;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EvaluationMapper extends BaseMapper<Evaluation> {
    List<Evaluation> getByMerchantId(Long merchantId);
}
