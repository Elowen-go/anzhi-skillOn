# 支付宝集成指南（沙箱环境）

## 📋 目录
- [快速开始](#快速开始)
- [沙箱环境配置](#沙箱环境配置)
- [后端集成](#后端集成)
- [前端集成](#前端集成)
- [测试支付](#测试支付)

---

## 🔥 重要说明

**✅ 不需要部署到服务器！**
**✅ 不需要真实资金！**
**✅ 本地开发就能用！**

---

## 快速开始

### 1. 登录支付宝开放平台

访问：https://open.alipay.com/

### 2. 进入沙箱环境

1. 登录后进入「控制台」
2. 找到「沙箱」（一般在侧边栏或顶部）
3. 点击进入「沙箱环境」

### 3. 获取沙箱账号

在沙箱环境页面，你会看到：
- **APPID**：沙箱应用ID
- **应用私钥**：需要生成
- **支付宝公钥**：平台提供
- **沙箱买家账号**：用于模拟付款
- **沙箱卖家账号**：用于模拟收款

---

## 沙箱环境配置

### 配置步骤

1. **生成密钥**
   - 下载「支付宝开放平台密钥工具」
   - 生成应用私钥和应用公钥
   - 把应用公钥上传到沙箱环境
   - 获取支付宝公钥

2. **记录以下信息**
```properties
# 支付宝沙箱配置
alipay.app-id=你的沙箱APPID
alipay.private-key=你的应用私钥
alipay.public-key=支付宝公钥
alipay.gateway-url=https://openapi.alipaydev.com/gateway.do
alipay.return-url=http://localhost:5173/payment/success
alipay.notify-url=https://你的-natapp-公网域名/alipay/notify
```

如果你在本地联调，推荐先运行 `update-natapp.ps1` 启动 NATAPP，再把脚本输出的 `notify_url` 填到支付宝沙箱回调配置里。

---

## 后端集成

### 添加依赖

在 `pom.xml` 中添加：
```xml
<dependency>
    <groupId>com.alipay.sdk</groupId>
    <artifactId>alipay-sdk-java</artifactId>
    <version>4.38.157.ALL</version>
</dependency>
```

### 创建配置类

创建 `AlipayConfig.java`：
```java
package com.skillon.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {
    private String appId;
    private String privateKey;
    private String publicKey;
    private String gatewayUrl;
    private String returnUrl;
    private String notifyUrl;
}
```

### 创建支付服务

创建 `AlipayService.java`：
```java
package com.skillon.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.skillon.config.AlipayConfig;
import com.skillon.entity.Order;
import org.springframework.stereotype.Service;

@Service
public class AlipayService {
    
    private final AlipayConfig alipayConfig;
    
    public AlipayService(AlipayConfig alipayConfig) {
        this.alipayConfig = alipayConfig;
    }
    
    /**
     * 创建支付订单
     */
    public String createPayOrder(Order order) throws AlipayApiException {
        // 初始化AlipayClient
        AlipayClient alipayClient = new DefaultAlipayClient(
            alipayConfig.getGatewayUrl(),
            alipayConfig.getAppId(),
            alipayConfig.getPrivateKey(),
            "json",
            "UTF-8",
            alipayConfig.getPublicKey(),
            "RSA2"
        );
        
        // 创建API请求
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setReturnUrl(alipayConfig.getReturnUrl());
        request.setNotifyUrl(alipayConfig.getNotifyUrl());
        
        // 填充业务参数
        request.setBizContent("{" +
            "\"out_trade_no\":\"" + order.getOrderNo() + "\"," +
            "\"total_amount\":\"" + order.getPrice() + "\"," +
            "\"subject\":\"" + order.getTitle() + "\"," +
            "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"" +
            "}");
        
        // 执行请求
        return alipayClient.pageExecute(request).getBody();
    }
}
```

### 创建支付控制器

创建 `AlipayController.java`：
```java
package com.skillon.controller;

import com.alipay.api.AlipayApiException;
import com.skillon.entity.Order;
import com.skillon.entity.Response;
import com.skillon.service.AlipayService;
import com.skillon.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alipay")
public class AlipayController {
    
    private final AlipayService alipayService;
    private final OrderService orderService;
    
    public AlipayController(AlipayService alipayService, OrderService orderService) {
        this.alipayService = alipayService;
        this.orderService = orderService;
    }
    
    /**
     * 创建支付
     */
    @PostMapping("/pay/{orderId}")
    public Response<String> pay(@PathVariable Long orderId) throws AlipayApiException {
        Order order = orderService.getById(orderId);
        if (order == null) {
            return Response.error("订单不存在");
        }
        String payForm = alipayService.createPayOrder(order);
        return Response.success(payForm);
    }
    
    /**
     * 支付同步回调
     */
    @GetMapping("/return")
    public String returnUrl() {
        return "redirect:/user/orders";
    }
    
    /**
     * 支付异步通知
     */
    @PostMapping("/notify")
    public String notifyUrl() {
        // 处理支付结果，更新订单状态
        return "success";
    }
}
```

### 修改现有支付逻辑

在 `OrderServiceImpl.java` 的 `payOrder` 方法中：
```java
@Override
public boolean payOrder(Long orderId, Integer paymentMethod) {
    Order order = getById(orderId);
    if (order == null || order.getStatus() != 0) {
        return false;
    }
    
    // 模拟支付成功（沙箱环境可以先这样测试）
    order.setStatus(2); // 待接单
    order.setPaymentMethod(paymentMethod);
    order.setPaymentTime(LocalDateTime.now());
    updateById(order);
    
    // 更新服务订单数
    ServiceEntity service = serviceService.getById(order.getServiceId());
    if (service != null) {
        service.setOrderCount(service.getOrderCount() + 1);
        serviceService.updateById(service);
    }
    
    // 发送通知
    Message message = new Message();
    message.setSenderId(1L);
    message.setReceiverId(order.getMerchantId());
    message.setContent("订单 " + order.getOrderNo() + " 已支付，请及时处理");
    message.setType(2);
    messageService.save(message);
    
    return true;
}
```

---

## 前端集成

### 修改支付页面

在 `Payment.vue` 中，修改 `handlePay` 方法：
```typescript
const handlePay = async () => {
  loading.value = true
  try {
    const orderId = route.query.orderId as string
    if (!orderId) {
      ElMessage.error('订单ID不存在')
      router.push('/user/orders')
      return
    }
    
    // 如果是支付宝支付，调用支付宝接口
    if (paymentMethod.value === '2') {
      const response = await fetch(`/api/alipay/pay/${orderId}`, {
        method: 'POST'
      })
      const result = await response.json()
      if (result.code === 200) {
        // 打开支付页面
        const div = document.createElement('div')
        div.innerHTML = result.data
        document.body.appendChild(div)
        const form = div.querySelector('form')
        if (form) {
          form.submit()
        }
      }
    } else {
      // 其他支付方式，直接模拟成功
      const response = await orderApi.payOrder(orderId, parseInt(paymentMethod.value)) as any
      let result = false
      if (response && response.data) {
        result = response.data.data ? !!response.data.data : !!response.data
      }
      
      if (result) {
        ElMessage.success('支付成功')
        router.push(`/user/order/${orderId}`)
      } else {
        ElMessage.error('支付失败')
      }
    }
  } catch (error) {
    ElMessage.error('支付失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
```

---

## 测试支付

### 1. 启动项目

```bash
# 后端
cd Skillon-backend
mvn spring-boot:run

# 前端
cd Skillon-frontend
npm run dev
```

### 2. 测试流程

1. **登录系统** → 创建订单
2. **选择支付宝支付** → 点击支付
3. **会跳转到沙箱支付页面**
4. **使用沙箱买家账号登录付款**
5. **支付成功后自动返回**

### 3. 沙箱账号

使用支付宝提供的：
- **买家账号**：沙箱环境提供
- **支付密码**：111111
- **余额**：无限（模拟）

---

## 📌 关键点总结

| 问题 | 答案 |
|------|------|
| 需要部署吗？ | ❌ 不需要，本地就行 |
| 需要Nginx吗？ | ❌ 不需要，先直接测试 |
| 需要真实资金吗？ | ❌ 不需要，沙箱是模拟的 |
| 需要申请吗？ | ✅ 需要，但很简单，免费 |

---

## 下一步

等你把沙箱环境跑通了，如果需要上线，再考虑部署和Nginx！
