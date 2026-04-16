package com.skillon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.skillon.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ComplaintMapper extends BaseMapper<Complaint> {
    @Select("SELECT c.* FROM complaint c JOIN `order` o ON c.order_id = o.id WHERE o.merchant_id = #{merchantId} ORDER BY c.create_time DESC")
    List<Complaint> getByMerchantId(@Param("merchantId") Long merchantId);
}
