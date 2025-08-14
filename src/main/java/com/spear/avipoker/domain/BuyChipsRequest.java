package com.spear.avipoker.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class BuyChipsRequest {

    private BigDecimal amount;
    private UserTableSession session;
    private UUID userUuid;

    public BuyChipsRequest( UserTableSession session, BigDecimal amount, UUID userUuid) {
        this.amount = amount;
        this.session = session;
        this.userUuid = userUuid;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public UserTableSession getSession() {
        return session;
    }

    public void setSession(UserTableSession session) {
        this.session = session;
    }

    public UUID getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(UUID userUuid) {
        this.userUuid = userUuid;
    }
}
