package entities;

import enums.MobilityState;
import interfaces.Advertisable;
import records.AdCampaign;
import records.TurnResult;
import world.WorldState;

import java.util.Objects;

public class StreetPosterBoy extends CharacterEntity {
    private int postersGlued;
    private boolean hiredBySpritz;

    public StreetPosterBoy(String name, int health, int coins, boolean hiredBySpritz) {
        super(name, health, coins, MobilityState.CAN_WALK);
        this.postersGlued = 0;
        this.hiredBySpritz = hiredBySpritz;
    }

    @Override
    public TurnResult act(WorldState world) {
        AdCampaign campaign = new AdCampaign(
                hiredBySpritz ? "К доктору Шприцу — быстро и надёжно!\n" : "Свежие товары на улицах!\n",
                enums.AdChannel.WALL_POSTER,
                hiredBySpritz ? 6 : 4,
                !hiredBySpritz
        );
        gluePosters(campaign, world);

        String text = hiredBySpritz
                ? name + " расклеил плакаты клиники Шприца (всего: " + postersGlued + ").\n"
                : name + " расклеил чужие плакаты на стенах (всего: " + postersGlued + ").\n";

        return new TurnResult(
                text);
    }

    public void gluePosters(AdCampaign ad, WorldState world) {
        if (ad == null) {
            return;
        }
        int addedPosters = Math.max(1, ad.hypePower() / 2);
        postersGlued += addedPosters;

        world.changeAdHype(ad.hypePower());
        Advertisable neznaika = world.getNeznaika();
        neznaika.applyAdvertisement(ad);

        for (LunarShorty shorty : world.getResidents()) {
            Advertisable target = shorty;
            target.applyAdvertisement(ad);
        }

        for (CityAsset asset : world.getAssets()) {
            Advertisable target = asset;
            target.applyAdvertisement(ad);
        }
    }

    public int getPostersGlued() {
        return postersGlued;
    }

    public boolean isHiredBySpritz() {
        return hiredBySpritz;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StreetPosterBoy that)) return false;
        return postersGlued == that.postersGlued
                && hiredBySpritz == that.hiredBySpritz
                && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, postersGlued, hiredBySpritz);
    }

    @Override
    public String toString() {
        return "StreetPosterBoy{name='" + name + "', postersGlued=" + postersGlued
                + ", hiredBySpritz=" + hiredBySpritz + "}";
    }
}