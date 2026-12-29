package world;

import entities.*;
import enums.TimeOfDay;

import java.util.List;
import java.util.Random;

public class WorldState {
    private final DoctorSpritz doctor;
    private final Neznaika neznaika;
    private final NewspaperEditor editor;
    private final StreetPosterBoy posterBoy;
    private final RivalDoctor rivalDoctor;
    private final List<LunarShorty> residents;
    private final List<CityAsset> assets;
    private TimeOfDay timeOfDay;
    private int reputation;
    private int adHype;
    private int trust;
    private int panic;
    private int competitorInfluence;
    private int chaos;
    private final Random random;

    public WorldState(DoctorSpritz doctor, Neznaika neznaika, NewspaperEditor editor, StreetPosterBoy posterBoy, RivalDoctor rivalDoctor, List<LunarShorty> residents, List<CityAsset> assets, Random random) {
        this.doctor = doctor;
        this.neznaika = neznaika;
        this.editor = editor;
        this.posterBoy = posterBoy;
        this.rivalDoctor = rivalDoctor;
        this.residents = residents;
        this.assets = assets;
        this.random = random;
        this.timeOfDay = TimeOfDay.MORNING;
        this.reputation = 50;
        this.adHype = 10;
        this.trust = 50;
        this.panic = 15;
        this.competitorInfluence = 20;
        this.chaos = 10;
    }

    public void changeReputation(int delta) { reputation = clamp(reputation + delta); }
    public void changeAdHype(int delta) { adHype = clamp(adHype + delta); }
    public void changeTrust(int delta) { trust = clamp(trust + delta); }
    public void changePanic(int delta) { panic = clamp(panic + delta); }
    public void changeCompetitorInfluence(int delta) { competitorInfluence = clamp(competitorInfluence + delta); }
    public void changeChaos(int delta) { chaos = clamp(chaos + delta); }
    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    public void advanceTime() {
        if (timeOfDay == TimeOfDay.MORNING)
            timeOfDay = TimeOfDay.AFTERNOON;
        else if (timeOfDay == TimeOfDay.AFTERNOON)
            timeOfDay = TimeOfDay.EVENING;
    }

    public String resolveEnding() {
        if (chaos >= 85)
            return "Лунный интернет сошёл с ума";
        if (trust <= 15 && panic >= 55)
            return "Отмена года";
        if (competitorInfluence >= 75 && reputation < 45)
            return "Заговор конкурентов";
        if (doctor.getCoins() >= 130 && adHype >= 65)
            return "Миллионер с Холерной улицы";
        if (trust >= 70 && reputation >= 65 && panic < 50)
            return "Народный доктор";
        if (reputation < 25 || (panic >= 80 && trust < 35))
            return "Идеальный провал";
        return "Лунный компромисс";
    }

    public DoctorSpritz getDoctor() { return doctor; }
    public Neznaika getNeznaika() { return neznaika; }
    public NewspaperEditor getEditor() { return editor; }
    public StreetPosterBoy getPosterBoy() { return posterBoy; }
    public RivalDoctor getRivalDoctor() { return rivalDoctor; }
    public List<LunarShorty> getResidents() { return residents; }
    public List<CityAsset> getAssets() { return assets; }
    public TimeOfDay getTimeOfDay() { return timeOfDay; }
    public int getReputation() { return reputation; }
    public int getAdHype() { return adHype; }
    public int getTrust() { return trust; }
    public int getPanic() { return panic; }
    public int getCompetitorInfluence() { return competitorInfluence; }
    public int getChaos() { return chaos; }
    public Random getRandom() { return random; }
}
