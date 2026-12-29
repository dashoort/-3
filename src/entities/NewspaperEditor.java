package entities;

import enums.MobilityState;
import exceptions.AdCampaignException;
import records.AdCampaign;
import records.TurnResult;
import world.WorldState;

import java.util.Objects;

public class NewspaperEditor extends CharacterEntity {
    private final String newspaperName;
    private int trustLevel;

    public NewspaperEditor(String name, int health, int coins, String newspaperName, int trustLevel) {
        super(name, health, coins, MobilityState.CAN_WALK);
        this.newspaperName = newspaperName;
        this.trustLevel = trustLevel;
    }

    @Override
    public TurnResult act(WorldState world) {
        if (world.getReputation() < 5) {
            publishScandal(world);
            return new TurnResult(
                    "В газете «" + newspaperName + "» вышла разгромная статья о клинике Шприца!\n");
        }
        return new TurnResult(
                "Редактор готовит свежий номер газеты «" + newspaperName + "».");
    }

    public void printEdition(AdCampaign ad, WorldState world) throws AdCampaignException {
        if (ad == null || ad.slogan() == null || ad.slogan().isBlank()) {
            throw new AdCampaignException("Нельзя напечатать выпуск без текста слогана");
        }
        if (ad.hypePower() <= 0) {
            throw new AdCampaignException("Сила рекламы (hypePower) должна быть больше нуля");
        }
        if (ad.channel() == null || ad.channel() == enums.AdChannel.NONE) {
            throw new AdCampaignException("Не указан канал распространения рекламы");
        }
        if (trustLevel < 20) {
            throw new AdCampaignException("Редактор не доверяет клинике и отказался печатать рекламу");
        }

        world.changeAdHype(ad.hypePower());
        if (!ad.uselessProduct()) {
            world.changeReputation(2);
        }
        trustLevel = Math.min(100, trustLevel + 5);
    }

    public void publishScandal(WorldState world) {
        world.changeReputation(-6);
        world.changeAdHype(4);
        trustLevel = Math.max(0, trustLevel - 15);
    }

    public String getNewspaperName() {
        return newspaperName;
    }

    public int getTrustLevel() {
        return trustLevel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NewspaperEditor that)) return false;
        return trustLevel == that.trustLevel
                && Objects.equals(name, that.name)
                && Objects.equals(newspaperName, that.newspaperName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, newspaperName, trustLevel);
    }

    @Override
    public String toString() {
        return "NewspaperEditor{name='" + name + "', newspaper='" + newspaperName
                + "', trustLevel=" + trustLevel + "}";
    }
}