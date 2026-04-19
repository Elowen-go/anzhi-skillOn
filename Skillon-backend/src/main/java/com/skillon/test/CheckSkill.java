package com.skillon.test;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.skillon.entity.SkillExchange;
import com.skillon.mapper.SkillExchangeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CheckSkill implements CommandLineRunner {

    @Autowired
    private SkillExchangeMapper skillExchangeMapper;

    @Override
    public void run(String... args) throws Exception {
        // 测试类，不执行任何操作
    }
}
