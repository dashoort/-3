package entities;

import enums.MobilityState;
import interfaces.Advertisable;
import interfaces.Treatable;
import records.AdCampaign;
import records.TurnResult;
import world.WorldState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class LunarShorty extends CharacterEntity implements Advertisable, Treatable {
    private final boolean skeptic;
    private final List<String> purchasedItems; // список купленных товаров!!!

    public LunarShorty(String name, int health, int coins, MobilityState mobility, boolean skeptic) {
        super(name, health, coins, mobility);
        this.skeptic = skeptic;
        this.purchasedItems = new ArrayList<>();
    }

    @Override
    public TurnResult act(WorldState world) {
        if (health < 50 && coins >= world.getDoctor().getTreatmentFee()) {
            receiveTreatment(world.getDoctor().getTreatmentFee());
            world.getDoctor().changeCoins(world.getDoctor().getTreatmentFee());
            return new TurnResult(
                    name + " пришёл к доктору Шприцу и поправил здоровье.\n");
        }

        if (mobility == MobilityState.BEDRIDDEN_CALLING) {
            return new TurnResult(
                    name + " остаётся дома и звонит в клинику по телефону.\n");
        }

        return new TurnResult(
                name + " прогуливается по Холерной улице и обсуждает новости.\n");
    }

    @Override
    public void applyAdvertisement(AdCampaign campaign) {
        if (campaign == null) {
            return;
        }
        int threshold = skeptic ? 12 : 5;
        if (campaign.hypePower() >= threshold && !campaign.uselessProduct()) {
            purchasedItems.add("Рекламный набор: " + campaign.slogan());
        }
    }

    @Override // получение лечения из интерфейса Treatable
    public void receiveTreatment(int fee) {
        int payment = Math.min(coins, Math.max(0, fee));
        changeCoins(-payment);
        changeHealth(25);
        health = Math.min(100, health);
        if (health >= 70) {
            setMobility(MobilityState.CAN_WALK);
        } else if (mobility == MobilityState.RECOVERED) {
            setMobility(MobilityState.CAN_WALK);
        }
        if (health == 100) {
            setMobility(MobilityState.RECOVERED);
        }
    }

    public boolean isSkeptic() {
        return skeptic;
    }

    public void addPurchasedItem(String item) {
        purchasedItems.add(item);
    }

    public List<String> getPurchasedItemsSnapshot() {
        return Collections.unmodifiableList(purchasedItems);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LunarShorty that)) return false;
        return skeptic == that.skeptic && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, skeptic);
    }

    @Override
    public String toString() {
        return "LunarShorty{name='" + name + "', health=" + health
                + ", coins=" + coins + ", mobility=" + mobility
                + ", skeptic=" + skeptic + ", items=" + purchasedItems.size() + "}";
    }
}