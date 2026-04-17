import request from './request'

export const userCouponApi = {
  claimCoupon: (userId: number, couponId: number) => {
    return request.post(`/user-coupons/claim/${couponId}?userId=${userId}`)
  },
  
  getUserCoupons: (userId: number) => {
    return request.get(`/user-coupons/user/${userId}`)
  },
  
  useCoupon: (userCouponId: number, orderId: number) => {
    return request.post(`/user-coupons/use/${userCouponId}?orderId=${orderId}`)
  },
  
  checkClaim: (userId: number, couponId: number) => {
    return request.get(`/user-coupons/check?userId=${userId}&couponId=${couponId}`)
  }
}
