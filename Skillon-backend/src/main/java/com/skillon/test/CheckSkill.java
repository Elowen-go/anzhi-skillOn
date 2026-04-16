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
        // 检查id为2043520076790460400的技能
        Long skillId = 2043520076790460400L;
        SkillExchange skill = skillExchangeMapper.selectById(skillId);
        if (skill != null) {
            System.out.println("技能存在:");
            System.out.println("id: " + skill.getId());
            System.out.println("title: " + skill.getTitle());
            System.out.println("description: " + skill.getDescription());
            System.out.println("iCan: " + skill.getICan());
            System.out.println("iWant: " + skill.getIWant());
        } else {
            System.out.println("技能不存在: " + skillId);
        }

        // 检查所有技能
        System.out.println("\n所有技能:");
        for (SkillExchange s : skillExchangeMapper.selectList(null)) {
            System.out.println("id: " + s.getId() + ", title: " + s.getTitle());
        }
    }
}
