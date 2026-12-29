package entities;

import enums.MobilityState;
import records.TurnResult;
import world.WorldState;

import java.util.Objects;

public class RivalDoctor extends CharacterEntity {
    private int influence;
    private int patientsStolen;

    public RivalDoctor(String name, int health, int coins, int influence) {
        super(name, health, coins, MobilityState.CAN_WALK);
        this.influence = Math.max(0, Math.min(100, influence));
    }

    public TurnResult startCampaign(WorldState world, boolean aggressive) {
        int reputationLoss = aggressive ? 7 : 3;
        int hype = aggressive ? 12 : 6;
        influence = Math.min(100, influence + (aggressive ? 15 : 7));
        patientsStolen += aggressive ? 4 : 2;
        world.changeReputation(-reputationLoss);
        world.changeAdHype(hype);
        world.changeCompetitorInfluence(aggressive ? 15 : 7);
        world.changePanic(aggressive ? 10 : 4);
        return new TurnResult(name + (aggressive ? " выпустил громкое разоблачение и переманил часть пациентов." : " осторожно напомнил жителям, что на Луне есть и другие врачи."));
    }

    @Override
    public TurnResult act(WorldState world) {
        return startCampaign(world, world.getReputation() > 35);
    }

    public int getInfluence() { return influence; }
    public int getPatientsStolen() { return patientsStolen; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RivalDoctor that)) return false;
        return Objects.equals(name, that.name);
    }
    @Override public int hashCode() { return Objects.hash(name); }
    @Override public String toString() {
        return "RivalDoctor{name='" + name + "', influence=" + influence + ", patientsStolen=" + patientsStolen + "}";
    }
}
