package com.vendo.fidelite_service.loyaltyaccount;

import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevel;
import com.vendo.fidelite_service.loyaltylevel.LoyaltyLevelMapper;

public class LoyaltyAccountMapper {

    private LoyaltyAccountMapper() {}

    public static LoyaltyAccount toEntity(LoyaltyAccountRequest request, LoyaltyLevel level) {
        LoyaltyAccount account = new LoyaltyAccount();
        account.setCustomerId(request.customerId());
        account.setTotalPoints(request.totalPoints());
        account.setLevel(level);
        return account;
    }

    public static LoyaltyAccountResponse toResponse(LoyaltyAccount account) {
        return new LoyaltyAccountResponse(
                account.getId(),
                account.getCustomerId(),
                account.getTotalPoints(),
                account.getLevel() != null ? LoyaltyLevelMapper.toResponse(account.getLevel()) : null,
                account.getCreatedAt()
        );
    }
}
