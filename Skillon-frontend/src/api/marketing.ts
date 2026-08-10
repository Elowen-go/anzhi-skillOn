import request from './request'

// 营销工具相关API
export const marketingApi = {
  // 优惠券相关API
  coupon: {
    // 获取商家的优惠券列表
    getCouponsByMerchantId: async (merchantId: string | number) => {
      return request.get(`/coupons/merchant/${merchantId}`)
    },

    // 获取商家可领取的优惠券列表（用户端）
    getAvailableCouponsByMerchantId: async (merchantId: string | number) => {
      return request.get(`/coupons/merchant/${merchantId}`)
    },

    // 获取优惠券详情
    getCouponDetail: async (couponId: string | number) => {
      return request.get(`/coupons/${couponId}`)
    },

    // 创建优惠券
    createCoupon: async (coupon: any) => {
      return request.post('/coupons', coupon)
    },

    // 更新优惠券
    updateCoupon: async (couponId: string | number, coupon: any) => {
      return request.put(`/coupons/${couponId}`, coupon)
    },

    // 更新优惠券状态
    updateCouponStatus: async (couponId: string | number, status: number) => {
      return request.put(`/coupons/status/${couponId}`, {}, {
        params: { status }
      })
    },

    // 删除优惠券
    deleteCoupon: async (couponId: string | number) => {
      return request.delete(`/coupons/${couponId}`)
    }
  },

  // 商家相关API
  merchant: {
    // 获取商家详情
    getMerchantById: async (merchantId: string | number) => {
      return request.get(`/merchants/${merchantId}`)
    }
  },

  // 促销活动相关API
  promotion: {
    // 获取商家的促销活动列表
    getPromotionsByMerchantId: async (merchantId: string | number) => {
      return request.get(`/promotions/merchant/${merchantId}`)
    },

    // 创建促销活动
    createPromotion: async (promotion: any, serviceIds: Array<string | number>) => {
      return request.post('/promotions', {
        promotion,
        serviceIds
      })
    },

    // 更新促销活动
    updatePromotion: async (promotionId: string | number, promotion: any, serviceIds: Array<string | number>) => {
      return request.put(`/promotions/${promotionId}`, {
        promotion,
        serviceIds
      })
    },

    // 更新促销活动状态
    updatePromotionStatus: async (promotionId: string | number, status: number) => {
      return request.put(`/promotions/status/${promotionId}`, {}, {
        params: { status }
      })
    },

    // 获取促销活动关联的服务列表
    getServiceIdsByPromotionId: async (promotionId: string | number) => {
      return request.get(`/promotions/services/${promotionId}`)
    },

    // 删除促销活动
    deletePromotion: async (promotionId: string | number) => {
      return request.delete(`/promotions/${promotionId}`)
    }
  }
}
