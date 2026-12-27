package com.vendo.fidelite_service.loyaltylevel;

import jakarta.persistence.*;

@Entity
@Table(name = "loyalty_levels")
public class LoyaltyLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false)
    private int minPoints;

    @Column(nullable = false)
    private int maxPoints;

    @Column(nullable = false)
    private double rewardRate;

    public LoyaltyLevel() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getMinPoints() { return minPoints; }
    public void setMinPoints(int minPoints) { this.minPoints = minPoints; }

    public int getMaxPoints() { return maxPoints; }
    public void setMaxPoints(int maxPoints) { this.maxPoints = maxPoints; }

    public double getRewardRate() { return rewardRate; }
    public void setRewardRate(double rewardRate) { this.rewardRate = rewardRate; }
}
