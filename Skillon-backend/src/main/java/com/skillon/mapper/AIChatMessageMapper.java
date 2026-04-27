package com.skillon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skillon.entity.AIChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AIChatMessageMapper extends BaseMapper<AIChatMessage> {
}
