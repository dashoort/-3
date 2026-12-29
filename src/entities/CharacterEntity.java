package entities;

import enums.MobilityState;
import records.TurnResult;
import world.WorldState;

public abstract class CharacterEntity {
    protected String name;
    protected int health;
    protected int coins;
    protected MobilityState mobility;

    public CharacterEntity(String name, int health, int coins, MobilityState mobility) {
        this.name = name;
        this.health = health;
        this.coins = coins;
        this.mobility = mobility;
    }

    public abstract TurnResult act(WorldState world);

    public int getHealth() {
        return health;
    }

    public int getCoins() {
        return coins;
    }

    public MobilityState getMobility() {
        return mobility;
    }

    public void changeHealth(int delta) {
        this.health += delta;
    }

    public void changeCoins(int delta) {
        this.coins += delta;
    }

    public void setMobility(MobilityState mobility) {
        this.mobility = mobility;
    }
}