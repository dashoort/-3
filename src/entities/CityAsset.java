package entities;

import interfaces.Advertisable;
import records.AdCampaign;
import world.WorldState;

public abstract class CityAsset implements Advertisable {
    protected String title;
    protected int popularity;

    public CityAsset(String title, int popularity) {
        this.title = title;
        this.popularity = popularity;
    }

    public abstract void tickEconomy(WorldState world);

    @Override // метод из интерфейса Advertisable
    public void applyAdvertisement(AdCampaign campaign) {
        if (campaign != null) {
            this.popularity += campaign.hypePower();
        }
    }

    public String getTitle() {
        return title;
    }

    public int getPopularity() {
        return popularity;
    }

}