package entities;

import enums.MobilityState;
import interfaces.Advertisable;
import records.AdCampaign;
import records.TurnResult;
import world.WorldState;

import java.util.Objects;

public class Neznaika extends CharacterEntity implements Advertisable {
    private boolean onPorch;
    private int gossipRisk;

    public Neznaika(String name, int health, int coins, int gossipRisk) {
        super(name, health, coins, MobilityState.CAN_WALK);
        this.onPorch = false;
        this.gossipRisk = gossipRisk;
    }

    @Override
    public TurnResult act(WorldState world) {
        if (onPorch) {
            return speakToQueue(world);
        }
        return restInClinic();
    }

    @Override // метод интерфейса Advertisable
    public void applyAdvertisement(AdCampaign campaign) {
        if (campaign == null) {
            return;
        }
        gossipRisk = Math.min(100, gossipRisk + campaign.hypePower() / 2);
        if (campaign.uselessProduct()) {
            gossipRisk = Math.min(100, gossipRisk + 10);
        }
    }

    public TurnResult speakToQueue(WorldState world) {
        onPorch = true;
        int roll = world.getRandom().nextInt(100);
        if (roll < gossipRisk) {
            int repDelta = -4;
            world.changeReputation(repDelta);
            return new TurnResult(
                    name + " вышел на крыльцо и сболтнул лишнее про цены доктора Шприца.\n");
        }
        int repDelta = 3;
        world.changeReputation(repDelta);
        return new TurnResult(
                name + " уверенно позирует у входа и зазывает коротышек к доктору Шприцу.\n");
    }

    public TurnResult restInClinic() {
        onPorch = false;
        changeHealth(5);
        return new TurnResult(
                name + " отдыхает в клинике и не попадает в газетные скандалы.\n");
    }

    public boolean isOnPorch() {
        return onPorch;
    }

    public void setOnPorch(boolean onPorch) {
        this.onPorch = onPorch;
    }

    public int getGossipRisk() {
        return gossipRisk;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Neznaika that)) return false;
        return gossipRisk == that.gossipRisk && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, gossipRisk);
    }

    @Override
    public String toString() {
        return "Neznaika{name='" + name + "', onPorch=" + onPorch
                + ", gossipRisk=" + gossipRisk + ", health=" + health + "}";
    }
}