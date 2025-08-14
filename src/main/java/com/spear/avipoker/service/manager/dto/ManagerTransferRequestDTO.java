package com.spear.avipoker.service.manager.dto;

import java.math.BigDecimal;

/**
 * Created by Igor on 25/11/2020.
 */
public class ManagerTransferRequestDTO {
    private Integer userId;
    private BigDecimal amount;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
