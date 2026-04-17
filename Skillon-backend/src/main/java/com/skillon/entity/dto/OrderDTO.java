package com.skillon.entity.dto;

import com.skillon.entity.Order;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDTO {
    private String id;
    private String orderNo;
    private String userId;
    private String merchantId;
    private String serviceId;
    private BigDecimal price;
    private Integer status;
    private Integer paymentMethod;
    private LocalDateTime paymentTime;
    private LocalDateTime serviceTime;
    private LocalDateTime applyCompleteTime;
    private Integer isEvaluated;
    private Integer serviceMethod;
    private String serviceAddress;
    private String contactName;
    private String contactPhone;
    private String remark;
    private String refundReason;
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String serviceName;
    private String userName;

    public static OrderDTO fromOrder(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId().toString());
        dto.setOrderNo(order.getOrderNo());
        dto.setUserId(order.getUserId().toString());
        dto.setMerchantId(order.getMerchantId().toString());
        dto.setServiceId(order.getServiceId().toString());
        dto.setPrice(order.getPrice());
        dto.setStatus(order.getStatus());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setPaymentTime(order.getPaymentTime());
        dto.setServiceTime(order.getServiceTime());
        dto.setApplyCompleteTime(order.getApplyCompleteTime());
        dto.setIsEvaluated(order.getIsEvaluated());
        dto.setServiceMethod(order.getServiceMethod());
        dto.setServiceAddress(order.getServiceAddress());
        dto.setContactName(order.getContactName());
        dto.setContactPhone(order.getContactPhone());
        dto.setRemark(order.getRemark());
        dto.setRefundReason(order.getRefundReason());
        dto.setIsDeleted(order.getIsDeleted());
        dto.setCreateTime(order.getCreateTime());
        dto.setUpdateTime(order.getUpdateTime());
        return dto;
    }
}