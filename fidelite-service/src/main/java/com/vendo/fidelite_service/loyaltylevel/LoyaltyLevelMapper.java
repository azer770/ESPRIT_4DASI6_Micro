package com.vendo.fidelite_service.loyaltylevel;

public class LoyaltyLevelMapper {

    private LoyaltyLevelMapper() {}

    public static LoyaltyLevel toEntity(LoyaltyLevelRequest request) {
        LoyaltyLevel level = new LoyaltyLevel();
        level.setName(request.name());
        level.setMinPoints(request.minPoints());
        level.setMaxPoints(request.maxPoints());
        level.setRewardRate(request.rewardRate());
        return level;
    }

    public static LoyaltyLevelResponse toResponse(LoyaltyLevel level) {
        return new LoyaltyLevelResponse(
                level.getId(),
                level.getName(),
                level.getMinPoints(),
                level.getMaxPoints(),
                level.getRewardRate()
        );
    }
}
