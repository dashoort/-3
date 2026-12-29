package entities;

import enums.MobilityState;
import world.WorldState;

import java.util.Objects;

public class FactoryAsset extends CityAsset {
    private final String productName;
    private final boolean causesCold;
    private int revenue;

    public FactoryAsset(String title, int popularity, String productName, boolean causesCold) {
        super(title, popularity);
        this.productName = productName;
        this.causesCold = causesCold;
        this.revenue = 0;
    }

    @Override
    public void tickEconomy(WorldState world) {
        sellToShorties(world);
    }

    public void sellToShorties(WorldState world) {
        int chanceBase = Math.min(100, 20 + popularity * 5 + world.getAdHype() * 2);
        for (LunarShorty shorty : world.getResidents()) {
            int roll = world.getRandom().nextInt(100);
            if (roll < chanceBase && shorty.getCoins() >= 5) {
                shorty.changeCoins(-5);
                shorty.addPurchasedItem(productName);
                revenue += 5;

                if (causesCold && world.getRandom().nextBoolean()) {
                    shorty.changeHealth(-20);
                    if (shorty.getHealth() < 50) {
                        shorty.setMobility(MobilityState.BEDRIDDEN_CALLING);
                    }
                }
            }
        }
    }

    public String getProductName() {
        return productName;
    }

    public boolean isCausesCold() {
        return causesCold;
    }

    public int getRevenue() {
        return revenue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FactoryAsset that)) return false;
        return causesCold == that.causesCold
                && Objects.equals(title, that.title)
                && Objects.equals(productName, that.productName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, productName, causesCold);
    }

    @Override
    public String toString() {
        return "FactoryAsset{title='" + title + "', product='" + productName
                + "', popularity=" + popularity + ", revenue=" + revenue + "}";
    }
}