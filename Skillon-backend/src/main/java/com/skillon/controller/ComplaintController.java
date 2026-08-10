package com.skillon.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.skillon.entity.Complaint;
import com.skillon.entity.Merchant;
import com.skillon.entity.Order;
import com.skillon.entity.Response;
import com.skillon.entity.User;
import com.skillon.service.ComplaintService;
import com.skillon.service.MerchantService;
import com.skillon.service.OrderService;
import com.skillon.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 投诉控制器
 */
@RestController
@RequestMapping("/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private MerchantService merchantService;

    /**
     * 提交投诉
     * @param complaint 投诉实体
     * @return 是否提交成功或错误信息
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> submitComplaint(@RequestBody Complaint complaint,
                                             @AuthenticationPrincipal User currentUser) {
        if (complaint == null || currentUser == null) return Response.error(400, "Complaint is required");
        complaint.setUserId(currentUser.getId());
        // 根据订单ID获取商家ID
        if (complaint.getOrderId() != null) {
            Order order = null;
            // 先尝试通过订单号查询
            QueryWrapper<Order> orderQuery = new QueryWrapper<>();
            orderQuery.eq("order_no", complaint.getOrderId()).last("LIMIT 1");
            order = orderService.getOne(orderQuery);
            
            // 如果没找到，尝试通过订单ID查询
            if (order == null) {
                try {
                    Long orderIdLong = Long.parseLong(complaint.getOrderId());
                    order = orderService.getById(orderIdLong);
                } catch (NumberFormatException e) {
                    // 不是数字ID，忽略
                }
            }
            
            if (order != null) {
                if (!isAdmin(currentUser) && !currentUser.getId().equals(order.getUserId())) {
                    throw new AccessDeniedException("Order does not belong to current user");
                }
                complaint.setMerchantId(order.getMerchantId());
            }
        }
        
        // 如果没有通过订单获取到商家ID，尝试通过targetUserId获取
        if (complaint.getMerchantId() == null && complaint.getTargetUserId() != null) {
            // 检查targetUserId是否是商家
            QueryWrapper<Merchant> merchantQuery = new QueryWrapper<>();
            merchantQuery.eq("user_id", complaint.getTargetUserId()).last("LIMIT 1");
            Merchant merchant = merchantService.getOne(merchantQuery);
            if (merchant != null) {
                complaint.setMerchantId(merchant.getId());
            }
        }
        
        boolean result = complaintService.submitComplaint(complaint);
        return Response.success(result);
    }


    /**
     * 获取用户提交的投诉列表
     * @param userId 用户ID
     * @return 投诉实体列表
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<Complaint>> getByUserId(@PathVariable Long userId,
                                                 @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(userId, currentUser);
        List<Complaint> complaints = complaintService.getByUserId(userId);
        return Response.success(complaints);
    }

    /**
     * 获取用户接收的投诉列表
     * @param targetUserId 目标用户ID
     * @return 投诉实体列表
     */
    @GetMapping("/target/{targetUserId}")
    @PreAuthorize("isAuthenticated()")
    public Response<List<Complaint>> getByTargetUserId(@PathVariable Long targetUserId,
                                                       @AuthenticationPrincipal User currentUser) {
        assertSelfOrAdmin(targetUserId, currentUser);
        List<Complaint> complaints = complaintService.getByTargetUserId(targetUserId);
        return Response.success(complaints);
    }


    /**
     * 获取投诉状态列表
     * @param status 投诉状态
     * @return 投诉实体列表
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<List<Complaint>> getByStatus(@PathVariable Integer status) {
        List<Complaint> complaints = complaintService.getByStatus(status);
        return Response.success(complaints);
    }


    /**
     * 处理投诉
     * @param id 投诉ID
     * @param status 投诉状态
     * @param processingNotes 处理备注
     * @return 是否处理成功或错误信息
     */
    @PutMapping("/process/{id}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<Boolean> processComplaint(@PathVariable Long id, @RequestParam Integer status,
                                              @RequestParam String processingNotes,
                                              @AuthenticationPrincipal User currentUser) {
        if (!canProcess(complaintService.getById(id), currentUser)) {
            throw new AccessDeniedException("No permission to process complaint");
        }
        boolean result = complaintService.processComplaint(id, status, processingNotes);
        return Response.success(result);
    }

    /**
     * 获取投诉详情
     * @param id 投诉ID
     * @return 投诉实体或错误信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response<Complaint> getById(@PathVariable Long id,
                                       @AuthenticationPrincipal User currentUser) {
        Complaint complaint = complaintService.getById(id);
        if (!canView(complaint, currentUser)) throw new AccessDeniedException("No permission to view complaint");
        return Response.success(complaint);
    }

    /**
     * 删除投诉
     * @param id 投诉ID
     * @return 是否删除成功或错误信息
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response<Boolean> delete(@PathVariable Long id,
                                    @AuthenticationPrincipal User currentUser) {
        Complaint complaint = complaintService.getById(id);
        if (complaint == null || (!isAdmin(currentUser)
                && !currentUser.getId().equals(complaint.getUserId()))) {
            throw new AccessDeniedException("No permission to delete complaint");
        }
        boolean result = complaintService.removeById(id);
        return Response.success(result);
    }
    
    @GetMapping("/merchant/{merchantId}")
    @PreAuthorize("hasAnyRole('MERCHANT', 'ADMIN')")
    public Response<List<Complaint>> getByMerchantId(@PathVariable Long merchantId,
                                                      @AuthenticationPrincipal User currentUser) {
        if (!canManageMerchant(merchantId, currentUser)) throw new AccessDeniedException("No permission to view merchant complaints");
        List<Complaint> complaints = complaintService.getByMerchantId(merchantId);
        // 只返回服务投诉（类型0）
        complaints = complaints.stream().filter(c -> c.getComplaintType() == 0).toList();
        return Response.success(complaints);
    }
    
    /**
     * 获取所有投诉列表（管理端）
     * @param page 页码
     * @param size 每页大小
     * @param status 状态筛选（可选）
     * @param complaintType 投诉类型筛选（可选）
     * @param keyword 关键词搜索（可选）
     * @return 投诉列表
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Map<String, Object>> getAllComplaints(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer complaintType,
            @RequestParam(required = false) String keyword) {
        
        List<Complaint> complaints = complaintService.list();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        // 筛选
        List<Complaint> filteredComplaints = new ArrayList<>(complaints);
        if (status != null) {
            filteredComplaints = filteredComplaints.stream()
                    .filter(c -> c.getStatus().equals(status))
                    .collect(Collectors.toList());
        }
        if (complaintType != null) {
            filteredComplaints = filteredComplaints.stream()
                    .filter(c -> c.getComplaintType().equals(complaintType))
                    .collect(Collectors.toList());
        }
        if (keyword != null && !keyword.isEmpty()) {
            filteredComplaints = filteredComplaints.stream()
                    .filter(c -> {
                        // 获取投诉人信息
                        User complainant = userService.getById(c.getUserId());
                        String complainantName = complainant != null ? 
                            (complainant.getNickname() != null ? complainant.getNickname() : complainant.getUsername()) : "";
                        
                        // 获取被投诉人信息
                        String targetName = "未知";
                        
                        if (c.getComplaintType() == 0 || c.getComplaintType() == 1) {
                            // 服务投诉或对商家的投诉，优先使用merchantId获取商家信息
                            if (c.getMerchantId() != null) {
                                Merchant merchant = merchantService.getById(c.getMerchantId());
                                if (merchant != null) {
                                    targetName = merchant.getMerchantName() != null ? merchant.getMerchantName() : "未知商家";
                                }
                            }
                            
                            // 如果merchantId没找到，尝试通过订单获取
                            if ("未知".equals(targetName) && c.getOrderId() != null) {
                                Order order = null;
                                QueryWrapper<Order> orderQuery = new QueryWrapper<>();
                                orderQuery.eq("order_no", c.getOrderId()).last("LIMIT 1");
                                order = orderService.getOne(orderQuery);
                                
                                if (order == null) {
                                    try {
                                        Long orderIdLong = Long.parseLong(c.getOrderId());
                                        order = orderService.getById(orderIdLong);
                                    } catch (NumberFormatException e) {
                                        // 忽略
                                    }
                                }
                                
                                if (order != null && order.getMerchantId() != null) {
                                    Merchant merchant = merchantService.getById(order.getMerchantId());
                                    if (merchant != null) {
                                        targetName = merchant.getMerchantName() != null ? merchant.getMerchantName() : "未知商家";
                                    }
                                }
                            }
                            
                            // 如果通过订单也没找到，尝试通过targetUserId查找
                            if ("未知".equals(targetName) && c.getTargetUserId() != null) {
                                User targetUser = userService.getById(c.getTargetUserId());
                                if (targetUser != null) {
                                    QueryWrapper<Merchant> merchantQuery = new QueryWrapper<>();
                                    merchantQuery.eq("user_id", c.getTargetUserId()).last("LIMIT 1");
                                    Merchant merchant = merchantService.getOne(merchantQuery);
                                    if (merchant != null) {
                                        targetName = merchant.getMerchantName() != null ? merchant.getMerchantName() : "未知商家";
                                    } else {
                                        targetName = targetUser.getNickname() != null ? targetUser.getNickname() : targetUser.getUsername();
                                    }
                                }
                            }
                        } else {
                            // 其他类型的投诉，获取用户信息
                            User targetUser = userService.getById(c.getTargetUserId());
                            if (targetUser != null) {
                                targetName = targetUser.getNickname() != null ? targetUser.getNickname() : targetUser.getUsername();
                            }
                        }
                        
                        return complainantName.toLowerCase().contains(keyword.toLowerCase()) ||
                               targetName.toLowerCase().contains(keyword.toLowerCase()) ||
                               (c.getContent() != null && c.getContent().toLowerCase().contains(keyword.toLowerCase()));
                    })
                    .collect(Collectors.toList());
        }
        
        // 转换投诉数据，添加用户信息
        List<Map<String, Object>> complaintList = new ArrayList<>();
        for (Complaint complaint : filteredComplaints) {
            Map<String, Object> cMap = new HashMap<>();
            cMap.put("id", complaint.getId());
            cMap.put("userId", complaint.getUserId());
            cMap.put("targetUserId", complaint.getTargetUserId());
            cMap.put("orderId", complaint.getOrderId());
            cMap.put("content", complaint.getContent());
            cMap.put("evidence", complaint.getEvidence());
            cMap.put("status", complaint.getStatus());
            cMap.put("complaintType", complaint.getComplaintType());
            cMap.put("processingNotes", complaint.getProcessingNotes());
            cMap.put("createTime", complaint.getCreateTime() != null ? complaint.getCreateTime().format(formatter) : null);
            cMap.put("updateTime", complaint.getUpdateTime() != null ? complaint.getUpdateTime().format(formatter) : null);
            
            // 获取投诉人信息
            User complainant = userService.getById(complaint.getUserId());
            if (complainant != null) {
                cMap.put("complainantName", complainant.getNickname() != null ? complainant.getNickname() : complainant.getUsername());
            } else {
                cMap.put("complainantName", "未知用户");
            }
            
            // 获取被投诉人信息
            String targetUserName = "未知";
            
            if (complaint.getComplaintType() == 0 || complaint.getComplaintType() == 1) {
                // 服务投诉或对商家的投诉，优先使用merchantId获取商家信息
                if (complaint.getMerchantId() != null) {
                    Merchant merchant = merchantService.getById(complaint.getMerchantId());
                    if (merchant != null) {
                        targetUserName = merchant.getMerchantName() != null ? merchant.getMerchantName() : "未知商家";
                    }
                }
                
                // 如果merchantId没找到，尝试通过订单获取
                if ("未知".equals(targetUserName) && complaint.getOrderId() != null) {
                    Order order = null;
                    QueryWrapper<Order> orderQuery = new QueryWrapper<>();
                    orderQuery.eq("order_no", complaint.getOrderId()).last("LIMIT 1");
                    order = orderService.getOne(orderQuery);
                    
                    if (order == null) {
                        try {
                            Long orderIdLong = Long.parseLong(complaint.getOrderId());
                            order = orderService.getById(orderIdLong);
                        } catch (NumberFormatException e) {
                            // 忽略
                        }
                    }
                    
                    if (order != null && order.getMerchantId() != null) {
                        Merchant merchant = merchantService.getById(order.getMerchantId());
                        if (merchant != null) {
                            targetUserName = merchant.getMerchantName() != null ? merchant.getMerchantName() : "未知商家";
                        }
                    }
                }
                
                // 如果通过订单也没找到，尝试通过targetUserId查找
                if ("未知".equals(targetUserName) && complaint.getTargetUserId() != null) {
                    User targetUser = userService.getById(complaint.getTargetUserId());
                    if (targetUser != null) {
                        QueryWrapper<Merchant> merchantQuery = new QueryWrapper<>();
                        merchantQuery.eq("user_id", complaint.getTargetUserId()).last("LIMIT 1");
                        Merchant merchant = merchantService.getOne(merchantQuery);
                        if (merchant != null) {
                            targetUserName = merchant.getMerchantName() != null ? merchant.getMerchantName() : "未知商家";
                        } else {
                            targetUserName = targetUser.getNickname() != null ? targetUser.getNickname() : targetUser.getUsername();
                        }
                    }
                }
            } else {
                // 其他类型的投诉，获取用户信息
                User targetUser = userService.getById(complaint.getTargetUserId());
                if (targetUser != null) {
                    targetUserName = targetUser.getNickname() != null ? targetUser.getNickname() : targetUser.getUsername();
                }
            }
            cMap.put("targetUserName", targetUserName);
            
            complaintList.add(cMap);
        }
        
        // 分页处理
        int total = complaintList.size();
        int start = (page - 1) * size;
        int end = Math.min(start + size, complaintList.size());
        List<Map<String, Object>> pagedList = start < complaintList.size() ? complaintList.subList(start, end) : new ArrayList<>();
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", pagedList);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return Response.success(result);
    }
    
    /**
     * 按投诉类型获取投诉列表
     * @param complaintType 投诉类型：0-服务投诉，1-对商家的投诉
     * @return 投诉实体列表
     */
    @GetMapping("/type/{complaintType}")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<List<Complaint>> getByComplaintType(@PathVariable Integer complaintType) {
        List<Complaint> complaints = complaintService.list();
        complaints = complaints.stream().filter(c -> c.getComplaintType() == complaintType).toList();
        return Response.success(complaints);
    }
    
    /**
     * 获取待处理投诉数量（管理员用，只统计对商家的投诉）
     * @return 待处理投诉数量
     */
    @GetMapping("/pending/count")
    @PreAuthorize("hasRole('ADMIN')")
    public Response<Long> getPendingComplaintCount() {
        List<Complaint> complaints = complaintService.list();
        // 只统计对商家的投诉（类型1）且状态为0（待处理）
        long count = complaints.stream().filter(c -> c.getStatus() == 0 && c.getComplaintType() == 1).count();
        return Response.success(count);
    }

    private void assertSelfOrAdmin(Long targetUserId, User currentUser) {
        if (targetUserId == null || currentUser == null
                || (!isAdmin(currentUser) && !targetUserId.equals(currentUser.getId()))) {
            throw new AccessDeniedException("No permission to view complaints");
        }
    }

    private boolean canView(Complaint complaint, User currentUser) {
        if (complaint == null || currentUser == null) return false;
        if (isAdmin(currentUser) || currentUser.getId().equals(complaint.getUserId())
                || currentUser.getId().equals(complaint.getTargetUserId())) return true;
        return canManageMerchant(complaint.getMerchantId(), currentUser);
    }

    private boolean canProcess(Complaint complaint, User currentUser) {
        if (complaint == null || currentUser == null) return false;
        if (isAdmin(currentUser)) return true;
        return Integer.valueOf(0).equals(complaint.getComplaintType())
                && canManageMerchant(complaint.getMerchantId(), currentUser);
    }

    private boolean canManageMerchant(Long merchantId, User currentUser) {
        if (merchantId == null || currentUser == null) return false;
        if (isAdmin(currentUser)) return true;
        Merchant merchant = merchantService.getByUserId(currentUser.getId());
        return merchant != null && merchantId.equals(merchant.getId());
    }

    private boolean isAdmin(User currentUser) {
        return currentUser != null && Integer.valueOf(1).equals(currentUser.getRole());
    }
}
