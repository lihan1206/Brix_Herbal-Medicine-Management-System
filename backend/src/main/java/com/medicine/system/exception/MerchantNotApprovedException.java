package com.medicine.system.exception;

public class MerchantNotApprovedException extends BusinessException {
    public MerchantNotApprovedException() {
        super(400, "商户未审核");
    }
    public MerchantNotApprovedException(String message) {
        super(400, message);
    }
}
